package com.sakshi.aijobmatcher.Utility;

import com.sakshi.aijobmatcher.enums.Section;

import java.text.Normalizer;
import java.util.Locale;

import static com.sakshi.aijobmatcher.Utility.RegexPatternUtil.*;
import static com.sakshi.aijobmatcher.Utility.RegexPatternUtil.BODY_PUNCTUATION;
import static com.sakshi.aijobmatcher.Utility.RegexPatternUtil.JOB_TITLE_PATTERN;
import static com.sakshi.aijobmatcher.Utility.RegexPatternUtil.TRAILING_COLON;
import static com.sakshi.aijobmatcher.Utility.ResumeSectionDetectorUtil.MAX_HEADING_CHAR_LENGTH;
import static com.sakshi.aijobmatcher.Utility.ResumeSectionDetectorUtil.MAX_HEADING_WORD_COUNT;

public class TextPreProcessingUtil {
    /**
     * Clean raw text from Tika: Unicode normalization, remove control characters,
     * replace common PDF artefacts.
     */
    public static String cleanText(String raw) {
        if (raw == null) return "";
        // Normalize Unicode (NFKC) to separate characters and diacritics
        String normalized = Normalizer.normalize(raw, Normalizer.Form.NFKC);
        // Remove control characters except newlines and carriage returns
        normalized = normalized.replaceAll("[\\p{Cc}&&[^\\n\\r]]", "");
        // Replace common PDF noise (e.g., �, ï¿½) – can be extended
        normalized = normalized.replace("�", "").replace("ï¿½", "");
        return normalized.strip();
    }

    /**
     * Normalize a raw line:
     * strip leading/trailing whitespace and collapse internal whitespace runs.
     */
    public static String normalize(String raw) {
        return raw.strip().replaceAll("\\s+", " ");
    }
    /**
     * Returns true if the entire line is a URL, email address, or mailto link.
     *
     * Uses {@code Pattern.matches()} which implicitly anchors at ^ and $,
     * so inline URLs embedded inside longer sentences are NOT matched.
     */
    public  static boolean isUrlLine(String line) {
        String t = line.trim();
        // Fast prefix checks first (O(1)) before regex
        if (t.matches("^(https?://|mailto:)[^\\s]+$")) return true;
        return URL_LINE_PATTERN.matcher(t).matches()
                || EMAIL_LINE_PATTERN.matcher(t).matches()
                || MAILTO_LINE_PATTERN.matcher(t).matches();
    }

    /**
     * Returns true if the line looks like a job title.
     * Used to detect EXPERIENCE content emitted by Tika without a preceding header.
     */
    public static boolean isJobTitleLine(String line) {
        if (line.length() > MAX_HEADING_CHAR_LENGTH) return false;
        return JOB_TITLE_PATTERN.matcher(line).matches();
    }

    /**
     * Heuristic: decides whether a line is plausible as a section heading.
     * (Now primarily used inside scoring; kept for backward compatibility.)
     */
    public static boolean isPlausibleHeading(String normalized) {
        if (normalized.length() > MAX_HEADING_CHAR_LENGTH) return false;

        String   bare  = TRAILING_COLON.matcher(normalized).replaceAll("").trim();
        String[] words = bare.split("\\s+");
        if (words.length > MAX_HEADING_WORD_COUNT) return false;

        // Reject bullet / numbered list items
        if (bare.matches("^[•\\-–—*>\\d]+[.)\\s].*")) return false;

        // Allow & and /; reject everything else in BODY_PUNCTUATION
        String punctuationTest = bare.replaceAll("[&/]", "");
        return !BODY_PUNCTUATION.matcher(punctuationTest).find();
    }

    /**
     * Classify a URL line into a target section based on domain.
     * Returns null if the URL should stay in the current section.
     */
    public static Section classifyUrl(String url) {
        String lower = url.toLowerCase(Locale.ENGLISH);
        if (lower.contains("github.com") || lower.contains("gitlab.com") || lower.contains("bitbucket.org"))
            return Section.PROJECTS;
        if (lower.contains("linkedin.com"))
            return Section.CONTACT;
        if (lower.contains("scholar.google.com") || lower.contains("doi.org") || lower.contains("pubmed"))
            return Section.PUBLICATIONS;
        if (lower.contains("stackoverflow.com") || lower.contains("medium.com") || lower.contains("dev.to"))
            return Section.SKILLS;  // or maybe PROJECTS, but skills is a good fallback
        // Default: keep in current section
        return null;
    }
}
