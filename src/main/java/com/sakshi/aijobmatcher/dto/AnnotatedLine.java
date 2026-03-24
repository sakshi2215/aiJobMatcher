package com.sakshi.aijobmatcher.dto;

import com.sakshi.aijobmatcher.enums.Section;

public class AnnotatedLine {
    private final String  rawLine;
    private final Section section;
    private final boolean isSectionHeader;

    public AnnotatedLine(String rawLine, Section section, boolean isSectionHeader) {
        this.rawLine         = rawLine;
        this.section         = section;
        this.isSectionHeader = isSectionHeader;
    }

    public String  getRawLine()      { return rawLine; }
    public Section getSection()      { return section; }
    public boolean isSectionHeader() { return isSectionHeader; }

    @Override
    public String toString() {
        return String.format("[%s%s] %s", section, isSectionHeader ? "*" : "", rawLine);
    }
}
