package com.sakshi.aijobmatcher.dto;



import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class JobMatchSummaryDTO {
    private List<MatchResponseDTO> jobs;
    private List<String> uniqueMissingSkills;
}