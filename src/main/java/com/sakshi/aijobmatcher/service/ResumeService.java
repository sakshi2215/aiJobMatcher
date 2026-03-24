package com.sakshi.aijobmatcher.service;

import com.sakshi.aijobmatcher.Utility.ResumeDocumentExtractor;
import com.sakshi.aijobmatcher.Utility.ResumeParser;
import com.sakshi.aijobmatcher.dto.ExperienceEntry;
import com.sakshi.aijobmatcher.dto.ProjectEntry;
import com.sakshi.aijobmatcher.dto.ResumeUploadResponse;
import com.sakshi.aijobmatcher.entity.Resume;
import com.sakshi.aijobmatcher.entity.ResumeSkill;
import com.sakshi.aijobmatcher.entity.Skill;
import com.sakshi.aijobmatcher.entity.SkillAlias;
import com.sakshi.aijobmatcher.entity.User;
import com.sakshi.aijobmatcher.enums.Section;
import com.sakshi.aijobmatcher.exception.ResourceNotFoundException;
import com.sakshi.aijobmatcher.exception.ResumeProcessingException;
import com.sakshi.aijobmatcher.repository.ResumeRepository;
import com.sakshi.aijobmatcher.repository.ResumeSkillRepository;
import com.sakshi.aijobmatcher.repository.SkillAliasRepository;
import com.sakshi.aijobmatcher.repository.SkillRepository;
import com.sakshi.aijobmatcher.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeService {

    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;
    private final SkillRepository skillRepository;
    private final SkillAliasRepository skillAliasRepository;
    private final ResumeSkillRepository resumeSkillRepository;

    // ─────────────────────────────────────────────────────────────────────────
    // Public API
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Main entry point called by the controller.
     * <p>
     * Orchestrates the full resume processing pipeline:
     * <ol>
     *   <li>Validate that the user exists</li>
     *   <li>Extract plain text from the uploaded file via Apache Tika</li>
     *   <li>Parse the text into structured sections (SKILLS, EXPERIENCE, etc.)</li>
     *   <li>Build a combined full-text string used for skill matching</li>
     *   <li>Match all DB skills against the text (exact → alias fallback)</li>
     *   <li>Persist the Resume entity and link the matched ResumeSkill rows</li>
     * </ol>
     *
     * @param userId ID of the owning user
     * @param file   the uploaded resume file (PDF, DOCX, etc.)
     * @return {@link ResumeUploadResponse} summary DTO
     */
    @Transactional
    public ResumeUploadResponse processResume(Long userId, MultipartFile file,  String resumeName) {
        log.info("Processing resume upload for userId={}, fileName={}", userId, file.getOriginalFilename());

        // 1. Validate user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + userId));

        // 2. Extract raw text from the file using Apache Tika
        String rawText = extractText(file);
        log.debug("Extracted {} characters of text from resume", rawText.length());

        // 3. Parse into structured sections
        Map<Section, Object> sections = parseResume(rawText);
        log.debug("Parsed {} sections from resume", sections.size());

        // 4. Build a single lowercase string from all section content
        String fullText = buildFullText(sections).toLowerCase();

        // 5. Match skills from DB against the full text
        Set<Skill> matchedSkills = extractAndMatchSkills(fullText);
        log.info("Matched {} skill(s) for userId={}", matchedSkills.size(), userId);

        // 6. Persist Resume entity
        Resume resume = buildAndSaveResume(user, rawText, file.getOriginalFilename());

        // 7. Persist ResumeSkill join-rows
        saveResumeSkills(resume, matchedSkills);

        // 8. Build and return the response DTO
        List<String> matchedSkillNames = matchedSkills.stream()
                .map(Skill::getName)
                .sorted()
                .collect(Collectors.toList());

        return ResumeUploadResponse.builder()
                .resumeId(resume.getId())
                .userId(user.getId())
                .matchedSkillCount(matchedSkills.size())
                .matchedSkills(matchedSkillNames)
                .message("Resume processed successfully.")
                .build();
    }

    /**
     * Debug helper — parses a resume file and returns raw structured sections
     * without persisting anything. Kept for development and testing purposes.
     *
     * @param file the uploaded file
     * @return section map ({@link Section} → list/object)
     */
    public Map<Section, Object> parseResumeOnly(MultipartFile file) {
        String rawText = extractText(file);
        return parseResume(rawText);
    }

    public void setActiveResume(Long userId, Long resumeId) {

        List<Resume> resumes = resumeRepository.findByUserId(userId);

        Resume selected = resumes.stream()
                .filter(r -> r.getId().equals(resumeId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Resume not found"));

        // deactivate all
        resumes.forEach(r -> r.setActive(false));

        // activate selected
        selected.setActive(true);

        resumeRepository.saveAll(resumes);
    }
    // ─────────────────────────────────────────────────────────────────────────
    // Private helpers
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Uses {@link ResumeDocumentExtractor} (Apache Tika) to extract plain text
     * from the uploaded file bytes. Wraps checked exceptions in a runtime
     * {@link ResumeProcessingException} so callers don't need to declare them.
     */
    private String extractText(MultipartFile file) {
        try {
            byte[] fileBytes = file.getBytes();
            String type = ResumeDocumentExtractor.detectDocType(fileBytes);
            log.debug("Detected document type: {}", type);
            return ResumeDocumentExtractor.extractContent(fileBytes);
        } catch (Exception e) {
            throw new ResumeProcessingException(
                    "Failed to extract text from resume file: " + file.getOriginalFilename(), e);
        }
    }

    /**
     * Delegates to {@link ResumeParser#parseResume(String)} to convert raw text
     * into an ordered map of sections. Wraps any unexpected errors.
     */
    private Map<Section, Object> parseResume(String rawText) {
        try {
            return ResumeParser.parseResume(rawText);
        } catch (Exception e) {
            throw new ResumeProcessingException("Failed to parse resume sections.", e);
        }
    }

    /**
     * Concatenates all text content from every parsed section into a single
     * string. Handles the three possible value types in the section map:
     * <ul>
     *   <li>{@code List<String>} — plain text lines (SKILLS, SUMMARY, etc.)</li>
     *   <li>{@code List<ExperienceEntry>} — structured experience entries</li>
     *   <li>{@code List<ProjectEntry>} — structured project entries</li>
     * </ul>
     *
     * @param sections result from {@link ResumeParser#parseResume(String)}
     * @return single concatenated text string (NOT lowercased — caller does this)
     */
    private String buildFullText(Map<Section, Object> sections) {
        StringBuilder sb = new StringBuilder();

        sections.forEach((section, value) -> {
            if (value instanceof List<?> items) {
                for (Object item : items) {
                    if (item instanceof String s) {
                        sb.append(s).append(" ");

                    } else if (item instanceof ExperienceEntry exp) {
                        // Include title and all description bullets
                        if (exp.getTitle() != null) sb.append(exp.getTitle()).append(" ");
                        if (exp.getDateRange() != null) sb.append(exp.getDateRange()).append(" ");
                        if (exp.getDescriptions() != null) {
                            exp.getDescriptions().forEach(d -> sb.append(d).append(" "));
                        }

                    } else if (item instanceof ProjectEntry proj) {
                        // technologies is a single String on ProjectEntry
                        if (proj.getName() != null) sb.append(proj.getName()).append(" ");
                        if (proj.getTechnologies() != null) sb.append(proj.getTechnologies()).append(" ");
                        if (proj.getDescriptions() != null) {
                            proj.getDescriptions().forEach(d -> sb.append(d).append(" "));
                        }
                    }
                }
            }
        });

        return sb.toString();
    }


    /**
     * Core skill-matching logic. Loads every skill from the database and checks
     * whether the full resume text (lowercased) contains that skill's name as a
     * word. If it does not, falls back to checking all aliases for that skill.
     *
     * <p><strong>Word-boundary matching:</strong> The text check uses
     * {@code contains(skillName.toLowerCase())} wrapped with a surrounding
     * pattern so "java" does not match "javascript". We use a simple regex
     * word-boundary check to avoid partial-word false positives.
     *
     * <p>Uses a {@link Set} internally to guarantee no duplicate skills are
     * collected, even if a skill appears multiple times in the text.
     *
     * @param fullTextLower lowercase version of the full resume text
     * @return de-duplicated set of matched {@link Skill} entities
     */
    private Set<Skill> extractAndMatchSkills(String fullTextLower) {
        Set<Skill> matched = new HashSet<>();

        // Load all skills from DB once — avoids N+1 queries
        List<Skill> allSkills = skillRepository.findAll();

        // Load all aliases from DB once
        List<SkillAlias> allAliases = skillAliasRepository.findAll();

        for (Skill skill : allSkills) {
            String skillNameLower = skill.getName().toLowerCase();

            if (containsSkillToken(fullTextLower, skillNameLower)) {
                // Exact match found — no need to check aliases
                log.debug("Exact match: '{}'", skill.getName());
                matched.add(skill);
            } else {
                // Alias fallback: check every alias whose parent is this skill
                boolean aliasMatched = allAliases.stream()
                        .filter(a -> a.getSkill() != null && a.getAlias() != null) // guard orphaned rows
                        .filter(a -> a.getSkill().getId().equals(skill.getId()))
                        .anyMatch(a -> containsSkillToken(fullTextLower, a.getAlias().toLowerCase()));

                if (aliasMatched) {
                    log.debug("Alias match: '{}' (via alias)", skill.getName());
                    matched.add(skill);
                }
            }
        }

        return matched;
    }

    /**
     * Checks whether {@code text} contains {@code token} as a whole word
     * (not as part of a longer word). Uses a simple regex with lookahead and
     * lookbehind word-boundary anchors so "java" won't match "javascript".
     *
     * @param text  lowercased resume text
     * @param token lowercased skill name or alias to look for
     * @return {@code true} if the token appears as a standalone word
     */
    private boolean containsSkillToken(String text, String token) {
        // Escape special regex chars in the token (e.g. "c++", "node.js")
        String escaped = java.util.regex.Pattern.quote(token);
        // Allow non-word chars (spaces, punctuation) or start/end of string around token
        String pattern = "(?<![\\w.+#])(" + escaped + ")(?![\\w.+#])";
        return java.util.regex.Pattern.compile(pattern)
                .matcher(text)
                .find();
    }

    /**
     * Builds and saves a {@link Resume} entity linked to the given user.
     * Sets {@code createdAt} to the current time.
     *
     * @param user    owning user entity
     * @param rawText full extracted text to store
     * @return the persisted {@link Resume} with assigned DB id
     */
    private Resume buildAndSaveResume(User user, String rawText, String resumeName) {
        // 1. Deactivate all existing resumes for this user
        List<Resume> existingResumes = resumeRepository.findByUserId(user.getId());
        existingResumes.forEach(r -> r.setActive(false));
        resumeRepository.saveAll(existingResumes);

        // 2. Save new resume as ACTIVE
        Resume resume = Resume.builder()
                .user(user)
                .name(resumeName)
                .resumeText(rawText)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();

        Resume saved = resumeRepository.save(resume);

        log.info("Saved ACTIVE Resume id={} for userId={}", saved.getId(), user.getId());

        return saved;
    }

    /**
     * Persists one {@link ResumeSkill} row per matched skill, linking the saved
     * resume to each skill. Saves all rows in a single batch call for efficiency.
     *
     * @param resume       the already-persisted resume
     * @param matchedSkills set of skills to link
     */
    private void saveResumeSkills(Resume resume, Set<Skill> matchedSkills) {
        List<ResumeSkill> resumeSkills = new ArrayList<>();

        for (Skill skill : matchedSkills) {
            resumeSkills.add(ResumeSkill.builder()
                    .resume(resume)
                    .skill(skill)
                    .build());
        }

        resumeSkillRepository.saveAll(resumeSkills);
        log.info("Saved {} ResumeSkill row(s) for resumeId={}", resumeSkills.size(), resume.getId());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Debug printer (kept for backward-compat; used by parseResumeOnly)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Prints every section to stdout. Useful during development.
     */
    public void printSections(Map<Section, Object> sections) {
        sections.forEach((section, value) -> {
            System.out.println("\n=== " + section + " ===");

            if (!(value instanceof List<?> list)) {
                System.out.println(value);
                return;
            }

            for (Object item : list) {
                if (item instanceof String s) {
                    System.out.println(s);
                } else if (item instanceof ExperienceEntry exp) {
                    System.out.println("Role: " + exp.getTitle());
                    System.out.println("Duration: " + exp.getDateRange());
                    exp.getDescriptions().forEach(System.out::println);
                } else if (item instanceof ProjectEntry proj) {
                    System.out.println("Project: " + proj.getName());
                    System.out.println("Tech: " + proj.getTechnologies());
                    proj.getDescriptions().forEach(System.out::println);
                } else {
                    System.out.println(item);
                }
            }
        });
    }
}