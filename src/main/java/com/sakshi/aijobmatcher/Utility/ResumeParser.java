package com.sakshi.aijobmatcher.Utility;

import com.sakshi.aijobmatcher.dto.AnnotatedLine;
import com.sakshi.aijobmatcher.dto.ExperienceEntry;
import com.sakshi.aijobmatcher.dto.ProjectEntry;
import com.sakshi.aijobmatcher.enums.Section;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import static com.sakshi.aijobmatcher.Utility.ResumeSectionDetectorUtil.detectSection;
import static com.sakshi.aijobmatcher.Utility.ResumeStructuredParserUtil.parseExperience;
import static com.sakshi.aijobmatcher.Utility.ResumeStructuredParserUtil.parseProjects;
import static com.sakshi.aijobmatcher.Utility.TextPreProcessingUtil.*;

public class ResumeParser {
    /**
     * Parse an entire resume text block (as produced by Apache Tika) into an
     * ordered map of Section → list-of-content-lines.
     *
     * <ul>
     *   <li>Lines before the first detected heading go into {@link Section#CONTACT}.</li>
     *   <li>Standalone URL / email lines are classified by domain and attached to
     *       the most appropriate section (GitHub → PROJECTS, LinkedIn → CONTACT, etc.).
     *       If no classification applies, they remain in the current section.</li>
     *   <li>Job‑title lines appearing inside {@link Section#SKILLS} are re‑routed
     *       to {@link Section#EXPERIENCE} to handle Tika merge artefacts.</li>
     *   <li>Empty sections are removed from the result.</li>
     * </ul>
     *
     * @param resumeText full resume as a multi‑line string (Tika output)
     * @return ordered {@link LinkedHashMap} preserving section order of appearance
     */
    public static Map<Section, Object> parseResume(String resumeText) {
        Map<Section, List<String>> result = new LinkedHashMap<>();

        if (resumeText == null || resumeText.isBlank()) parseStructuredSections(result);

        String[] lines          = resumeText.split("\\r?\\n");
        Section  currentSection = Section.CONTACT;
        result.put(currentSection, new ArrayList<>());

        for (String rawLine : lines) {
            String trimmed = rawLine.strip();
            if (trimmed.isEmpty()) continue;

            // Clean the line once
            String cleaned = cleanText(trimmed);

            // URL / email handling with classification
            if (isUrlLine(cleaned)) {
                Section targetSection = classifyUrl(cleaned);
                if (targetSection != null && targetSection != currentSection) {
                    // Switch to the classified section (but do NOT treat this line as a header)
                    currentSection = targetSection;
                    result.computeIfAbsent(currentSection, k -> new ArrayList<>());
                }
                // Add the URL to the current (possibly switched) section
                result.get(currentSection).add(cleaned);
                continue;
            }

            Section detected = detectSection(cleaned);

            if (detected != Section.UNKNOWN && detected != currentSection) {
                // Confirmed section header — switch context; do NOT add line as content
                currentSection = detected;
                result.computeIfAbsent(currentSection, k -> new ArrayList<>());

            } else if (detected == Section.UNKNOWN
                    && currentSection == Section.SKILLS
                    && isJobTitleLine(cleaned)) {
                // Tika merged EXPERIENCE content into SKILLS — re‑route to EXPERIENCE
                currentSection = Section.EXPERIENCE;
                result.computeIfAbsent(currentSection, k -> new ArrayList<>());
                result.get(currentSection).add(cleaned);

            } else {
                // Normal content line
                result.computeIfAbsent(currentSection, k -> new ArrayList<>()).add(cleaned);
            }
        }

        // Remove sections that ended up with no content lines
        result.entrySet().removeIf(e -> e.getValue().isEmpty());

        return parseStructuredSections(result);
    }

    /**
     * Annotate every line in a list with its resolved {@link Section} and a flag
     * indicating whether that line itself was the section header.
     *
     * @param lines raw lines from a resume
     * @return list of {@link AnnotatedLine} DTOs
     */
    public static List<AnnotatedLine> annotateLines(List<String> lines) {
        List<AnnotatedLine> result  = new ArrayList<>();
        Section             current = Section.CONTACT;

        for (String line : lines) {
            String cleaned = cleanText(line);
            Section detected = detectSection(cleaned);
            boolean isHeader = detected != Section.UNKNOWN && detected != current;
            if (isHeader) current = detected;
            result.add(new AnnotatedLine(cleaned, current, isHeader));
        }
        return result;
    }

    /**
     * After parsing a resume into sections, further process EXPERIENCE and PROJECTS
     * into structured entries. This method demonstrates the approach.
     *
     * @param sections the output of {@link #parseResume(String)}
     * @return a map with the same sections, but for EXPERIENCE and PROJECTS the value
     *         is replaced with a list of {@link ExperienceEntry} or {@link ProjectEntry}.
     */
    public static Map<Section, Object> parseStructuredSections(Map<Section, List<String>> sections) {
        Map<Section, Object> structured = new LinkedHashMap<>(sections);
        if (sections.containsKey(Section.EXPERIENCE)) {
            structured.put(Section.EXPERIENCE, parseExperience(sections.get(Section.EXPERIENCE)));
        }
        if (sections.containsKey(Section.PROJECTS)) {
            structured.put(Section.PROJECTS, parseProjects(sections.get(Section.PROJECTS)));
        }
        // Other sections remain as list of strings
        return structured;
    }

}
