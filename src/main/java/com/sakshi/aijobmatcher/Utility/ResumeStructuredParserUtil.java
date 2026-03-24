package com.sakshi.aijobmatcher.Utility;

import com.sakshi.aijobmatcher.dto.ExperienceEntry;
import com.sakshi.aijobmatcher.dto.ProjectEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static com.sakshi.aijobmatcher.Utility.RegexPatternUtil.datePattern;

public class ResumeStructuredParserUtil {


    /**
     * Parse a list of lines from an EXPERIENCE section into a list of ExperienceEntry objects.
     * Simple heuristic: date lines mark the start of a new entry, followed by title and company,
     * then bullet points.
     */
    public static List<ExperienceEntry> parseExperience(List<String> lines) {
        List<ExperienceEntry> entries = new ArrayList<>();
        ExperienceEntry current = null;
        // Simple date pattern: e.g., "Jan 2020 – Present", "2021-2022", "06/2019 - 08/2019"


        for (String line : lines) {

            // 1. If date found → start new entry
            if (datePattern.matcher(line).find()) {

                if (current != null) {
                    entries.add(current);
                }

                current = new ExperienceEntry();
                current.setDateRange(line);
                continue;
            }

            // 2. If no current yet → initialize (FIX for first entry)
            if (current == null) {
                current = new ExperienceEntry();
            }

            // 3. Title detection
            if (current.getTitle() == null || current.getTitle().isEmpty()) {
                current.setTitle(line);

                // 4. Bullet description
            } else if (line.trim().startsWith("•") || line.trim().startsWith("-")) {
                current.addDescription(line);

                // 5. Fallback
            } else {
                current.addDescription(line);
            }
        }
        if (current != null) entries.add(current);
        return entries;
    }

    public static List<ProjectEntry> parseProjects(List<String> lines) {
        List<ProjectEntry> entries = new ArrayList<>();
        ProjectEntry current = null;

        Pattern techPattern = Pattern.compile("(?i)(tech|stack|technologies|tools)[:\\-].*");

        for (String line : lines) {
            String trimmed = line.trim();

            // 1. New project detection
            if (isNewProjectLine(trimmed)) {

                if (current != null &&
                        current.getName() != null &&
                        !current.getName().isEmpty()) {
                    entries.add(current);
                }

                current = new ProjectEntry();

                // Handle "Project Name | Tech"
                if (trimmed.contains("|")) {
                    String[] parts = trimmed.split("\\|", 2);
                    current.setName(parts[0].trim());
                    current.setTechnologies(parts[1].trim());
                } else {
                    current.setName(trimmed);
                }

                continue;
            }


            if (current == null) {
                current = new ProjectEntry();
                current.setName(trimmed);
                continue;
            }

            // 2. Technologies detection (explicit or implicit)
            boolean looksLikeTech = trimmed.matches(
                    "(?i).*(java|python|spring|flask|react|node|mongodb|sql|opencv|tensorflow).*"
            );

            if (techPattern.matcher(trimmed).find() || looksLikeTech) {
                current.setTechnologies(trimmed);
                continue;
            }

            // 3. Bullet descriptions
            if (trimmed.startsWith("•") || trimmed.startsWith("-")) {
                current.getDescriptions().add(trimmed);
                continue;
            }

            // 4. URLs → treat as description
            if (trimmed.contains("http")) {
                current.getDescriptions().add(trimmed);
                continue;
            }

            // 5. Fallback → description
            current.getDescriptions().add(trimmed);
        }

        // अंतिम entry add करो
        if (current != null &&
                current.getName() != null &&
                !current.getName().isEmpty()) {
            entries.add(current);
        }

        return entries;
    }
    public static boolean isNewProjectLine(String line) {

        // Reject bullets
        if (line.startsWith("•") || line.startsWith("-")) return false;

        // Reject tech-like lines
        if (line.toLowerCase().matches(".*(java|python|spring|flask|react|node|mongodb|sql).*"))
            return false;

        // Reject URLs
        if (line.contains("http")) return false;

        // Reject long lines (likely descriptions)
        if (line.length() > 60) return false;

        // Accept if:
        // - contains "project"
        // - OR contains "|" (common format)
        // - OR contains "-" (project title pattern)
        return line.toLowerCase().contains("project")
                || line.contains("|")
                || line.contains(" - ");
    }

}
