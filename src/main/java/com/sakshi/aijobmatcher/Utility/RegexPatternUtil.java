package com.sakshi.aijobmatcher.Utility;

import java.util.regex.Pattern;

public class RegexPatternUtil {
    /** Punctuation that strongly indicates the line is body content, not a heading. */
    public static final Pattern BODY_PUNCTUATION = Pattern.compile("[,;()\\[\\]\"'@#$%^*+=<>]");

    /** A colon at the very end is a heading signal, not body punctuation. */
    public static final Pattern TRAILING_COLON = Pattern.compile(":+\\s*$");

    /**
     * Matches job title lines — used to recover EXPERIENCE content when Tika
     * merges it into the preceding section (typically SKILLS).
     */
    public static final Pattern JOB_TITLE_PATTERN = Pattern.compile(
            "(?i).*(\\bintern\\b|\\bengineer\\b|\\bdeveloper\\b|\\banalyst\\b|" +
                    "\\bmanager\\b|\\bconsultant\\b|\\barchitect\\b|\\bdesigner\\b|" +
                    "\\blead\\b|\\bassociate\\b|\\bexecutive\\b|\\bofficer\\b|" +
                    "\\bspecialist\\b|\\bcoordinator\\b|\\bml\\b|\\bai\\b|\\bdata\\b).*"
    );

    /**
     * Matches a full line that is entirely a URL.
     * Anchored with ^ and $ via .matches() so partial URLs inside sentences
     * do not trigger a false positive.
     */
    public static final Pattern URL_LINE_PATTERN = Pattern.compile(
            "(?i)(https?://|www\\.|ftp://)\\S+"
    );

    /**
     * Matches a full line that is entirely an email address.
     * Anchored: .matches() enforces ^ and $ automatically.
     */
    public static final Pattern EMAIL_LINE_PATTERN = Pattern.compile(
            "[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}"
    );

    /** Matches a full line that is a mailto: link. */
    public static final Pattern MAILTO_LINE_PATTERN = Pattern.compile(
            "(?i)mailto:\\S+"
    );
    public static final Pattern datePattern = Pattern.compile(
            "(?i)\\b(" +
                    // Month Year (Jan 2020, June 2019)
                    "(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec|" +
                    "January|February|March|April|May|June|July|August|September|October|November|December)" +
                    "\\s+\\d{4}" +

                    "|" +

                    // MM/YYYY
                    "\\d{1,2}/\\d{4}" +

                    "|" +

                    // Year only
                    "\\d{4}" +
                    ")" +
                    "\\s*([-–to]+\\s*(" +
                    "Present|Current|" +

                    // Month Year again
                    "(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec|" +
                    "January|February|March|April|May|June|July|August|September|October|November|December)" +
                    "\\s+\\d{4}" +

                    "|" +

                    "\\d{1,2}/\\d{4}" +

                    "|" +

                    "\\d{4}" +
                    "))?"
    );
}
