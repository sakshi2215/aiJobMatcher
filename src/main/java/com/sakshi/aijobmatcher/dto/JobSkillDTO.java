package com.sakshi.aijobmatcher.dto;


import com.sakshi.aijobmatcher.enums.SkillImportance;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class JobSkillDTO {

    private String skillName;
    private SkillImportance importance;

}