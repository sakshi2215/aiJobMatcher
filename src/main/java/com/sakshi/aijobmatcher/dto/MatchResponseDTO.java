package com.sakshi.aijobmatcher.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MatchResponseDTO {
    private String jobTitle;
    private String company;
    private String location;
    private double matchScore;
    private List<String> matchedSkills;
    private List<String> missingRequiredSkills;
    private List<String> missingPreferredSkills;

}