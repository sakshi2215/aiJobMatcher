package com.sakshi.aijobmatcher.Utility;

import com.sakshi.aijobmatcher.enums.Section;
import org.springframework.stereotype.Service;
import java.util.*;
import static com.sakshi.aijobmatcher.Utility.RegexPatternUtil.*;
import static com.sakshi.aijobmatcher.Utility.TextPreProcessingUtil.*;

/**
 * ResumeSectionDetector
 *
 * A flexible, multi-signal resume section detection service that combines:
 *  - Text cleaning (Unicode normalization, PDF noise removal)
 *  - Confidence‑based scoring for heading detection (exact matches, colon endings,
 *    length, word count, case, body punctuation penalties)
 *  - URL classification (GitHub → PROJECTS, LinkedIn → CONTACT, etc.)
 *  - Keyword matching against a rich dictionary of known section names
 *  - Lightweight heuristics (short line, no terminal punctuation, few words)
 *  - Job title heuristic to recover EXPERIENCE when Tika merges sections
 *  - Canonical mapping so downstream logic always sees standardized section names
 *
 * Handles: ALL-CAPS headings, Title Case headings, lowercase headings,
 *          "Section:" colon-suffixed headings, merged sections, and PDF noise.
 */
@Service
public class ResumeSectionDetectorUtil {


    private static final Map<String, Section> KEYWORD_MAP;

    static {
        Map<String, Section> m = new LinkedHashMap<>();

        // CONTACT
        m.put("contact information",          Section.CONTACT);
        m.put("contact details",              Section.CONTACT);
        m.put("personal information",         Section.CONTACT);
        m.put("personal details",             Section.CONTACT);
        m.put("contact",                      Section.CONTACT);

        // SUMMARY
        m.put("professional summary",         Section.SUMMARY);
        m.put("career summary",               Section.SUMMARY);
        m.put("career objective",             Section.SUMMARY);
        m.put("professional profile",         Section.SUMMARY);
        m.put("about me",                     Section.SUMMARY);
        m.put("overview",                     Section.SUMMARY);
        m.put("objective",                    Section.SUMMARY);
        m.put("profile",                      Section.SUMMARY);
        m.put("summary",                      Section.SUMMARY);

        // EDUCATION
        m.put("educational background",       Section.EDUCATION);
        m.put("academic background",          Section.EDUCATION);
        m.put("academic history",             Section.EDUCATION);
        m.put("academic qualifications",      Section.EDUCATION);
        m.put("qualifications",               Section.EDUCATION);
        m.put("degrees",                      Section.EDUCATION);
        m.put("education",                    Section.EDUCATION);

        // EXPERIENCE — longer/specific aliases first
        m.put("professional experience",      Section.EXPERIENCE);
        m.put("work experience",              Section.EXPERIENCE);
        m.put("employment history",           Section.EXPERIENCE);
        m.put("internship experience",        Section.EXPERIENCE);
        m.put("industry experience",          Section.EXPERIENCE);
        m.put("career history",               Section.EXPERIENCE);
        m.put("work history",                  Section.EXPERIENCE);
        m.put("job history",                   Section.EXPERIENCE);
        m.put("employment",                    Section.EXPERIENCE);
        m.put("internships",                   Section.EXPERIENCE);
        m.put("internship",                    Section.EXPERIENCE);
        m.put("experience",                    Section.EXPERIENCE);
        m.put("work",                          Section.EXPERIENCE);

        // SKILLS — longer/specific aliases first
        m.put("tools & technologies",         Section.SKILLS);
        m.put("programming languages",        Section.SKILLS);
        m.put("areas of expertise",           Section.SKILLS);
        m.put("technical expertise",          Section.SKILLS);
        m.put("core competencies",            Section.SKILLS);
        m.put("technical skills",             Section.SKILLS);
        m.put("software skills",              Section.SKILLS);
        m.put("core skills",                   Section.SKILLS);
        m.put("key skills",                    Section.SKILLS);
        m.put("competencies",                  Section.SKILLS);
        m.put("technologies",                  Section.SKILLS);
        m.put("expertise",                     Section.SKILLS);
        m.put("skills",                        Section.SKILLS);
        m.put("tools",                         Section.SKILLS);

        // PROJECTS
        m.put("personal projects",            Section.PROJECTS);
        m.put("academic projects",            Section.PROJECTS);
        m.put("notable projects",             Section.PROJECTS);
        m.put("side projects",                 Section.PROJECTS);
        m.put("key projects",                  Section.PROJECTS);
        m.put("portfolio",                     Section.PROJECTS);
        m.put("projects",                      Section.PROJECTS);

        // CERTIFICATIONS
        m.put("licenses & certifications",    Section.CERTIFICATIONS);
        m.put("professional certifications",  Section.CERTIFICATIONS);
        m.put("certifications",               Section.CERTIFICATIONS);
        m.put("certification",                Section.CERTIFICATIONS);
        m.put("accreditations",               Section.CERTIFICATIONS);
        m.put("credentials",                   Section.CERTIFICATIONS);
        m.put("licenses",                      Section.CERTIFICATIONS);
        m.put("training",                      Section.CERTIFICATIONS);

        // AWARDS — "achievements" and "accomplishments" inserted BEFORE "activities"
        // to prevent any future partial-match shadowing
        m.put("awards & honors",              Section.AWARDS);
        m.put("accomplishments",              Section.AWARDS);
        m.put("achievements",                  Section.AWARDS);
        m.put("recognition",                   Section.AWARDS);
        m.put("honours",                       Section.AWARDS);
        m.put("honors",                        Section.AWARDS);
        m.put("awards",                        Section.AWARDS);

        // PUBLICATIONS
        m.put("research papers",              Section.PUBLICATIONS);
        m.put("journal articles",             Section.PUBLICATIONS);
        m.put("publications",                  Section.PUBLICATIONS);
        m.put("research",                      Section.PUBLICATIONS);
        m.put("papers",                        Section.PUBLICATIONS);

        // LANGUAGES
        m.put("language proficiency",         Section.LANGUAGES);
        m.put("spoken languages",             Section.LANGUAGES);
        m.put("languages",                     Section.LANGUAGES);

        // VOLUNTEER
        m.put("extracurricular activities",   Section.VOLUNTEER);
        m.put("volunteer experience",         Section.VOLUNTEER);
        m.put("community service",            Section.VOLUNTEER);
        m.put("extracurricular",              Section.VOLUNTEER);
        m.put("volunteering",                  Section.VOLUNTEER);
        m.put("social work",                   Section.VOLUNTEER);
        m.put("volunteer",                     Section.VOLUNTEER);

        // INTERESTS — "activities" comes AFTER "extracurricular activities"
        // and after "achievements" so no substring collision
        m.put("hobbies & interests",          Section.INTERESTS);
        m.put("activities",                    Section.INTERESTS);
        m.put("interests",                     Section.INTERESTS);
        m.put("hobbies",                       Section.INTERESTS);

        // REFERENCES
        m.put("professional references",      Section.REFERENCES);
        m.put("references",                    Section.REFERENCES);
        m.put("referees",                      Section.REFERENCES);

        KEYWORD_MAP = Collections.unmodifiableMap(m);
    }

    // -------------------------------------------------------------------------
    // Heuristic tunables
    // -------------------------------------------------------------------------
    public static final int MAX_HEADING_WORD_COUNT  = 6;
    public static final int MAX_HEADING_CHAR_LENGTH = 60;


    /**
     * Detect the canonical section for a single line of resume text.
     *
     * Detection pipeline (stops at first confident match):
     * <ol>
     *   <li>Null / blank guard</li>
     *   <li>URL / email detection (but no longer returns Section.URL)</li>
     *   <li>Clean and normalize</li>
     *   <li>Compute confidence score based on exact/partial matches and heuristics</li>
     *   <li>If score above threshold, return best matching section; else UNKNOWN</li>
     * </ol>
     *
     * @param rawLine one line of text from a resume
     * @return the matched {@link Section}, or {@link Section#UNKNOWN}
     */
    public static Section detectSection(String rawLine) {
        if (rawLine == null) return Section.UNKNOWN;

        String cleaned = cleanText(rawLine);
        String normalized = normalize(cleaned);
        if (normalized.isEmpty()) return Section.UNKNOWN;

        if (isUrlLine(normalized)) return Section.UNKNOWN;

        // Step 2 — Strip trailing colon; produce lowercase bare key
        String bare      = TRAILING_COLON.matcher(normalized).replaceAll("").trim();
        String bareLower = bare.toLowerCase(Locale.ENGLISH);

        // Step 3 — Confidence scoring
        int score = 0;
        Section bestMatch = null;

        // Exact match (highest confidence)
        Section exact = KEYWORD_MAP.get(bareLower);
        if (exact != null) return exact;

        // Partial matches: collect all that apply, give bonus for length
        for (Map.Entry<String, Section> entry : KEYWORD_MAP.entrySet()) {
            if (bareLower.contains(entry.getKey())) {
                int bonus = entry.getKey().length() * 2;  // longer keys are more specific
                if (score < 30 + bonus) {   // prefer higher scoring matches
                    score = 30 + bonus;
                    bestMatch = entry.getValue();
                }
            }
        }

        // Heuristic signals
        if (normalized.endsWith(":")) score += 20;
        if (bare.length() <= MAX_HEADING_CHAR_LENGTH) score += 15;
        String[] words = bare.split("\\s+");
        if (words.length <= MAX_HEADING_WORD_COUNT) score += 10;
        // All caps or Title Case
        if (bare.matches("^[A-Z\\s]+$") || bare.matches("^[A-Z][a-z]+(\\s[A-Z][a-z]+)*$"))
            score += 5;
        // Body punctuation is a strong negative signal
        if (BODY_PUNCTUATION.matcher(bare).find()) score -= 50;

        // Step 4 — Decision
        final int CONFIDENCE_THRESHOLD = 50;
        if (score >= CONFIDENCE_THRESHOLD && bestMatch != null) {
            return bestMatch;
        }
        return Section.UNKNOWN;
    }

}