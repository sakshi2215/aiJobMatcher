package com.sakshi.aijobmatcher.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ExperienceEntry {
    private String dateRange;
    private String title;
    private List<String> descriptions = new ArrayList<>();

    public void setDateRange(String dateRange) { this.dateRange = dateRange; }
    public void setTitle(String title) { this.title = title; }
    public void addDescription(String desc) { descriptions.add(desc); }

    // Getters omitted for brevity; add as needed.
}
