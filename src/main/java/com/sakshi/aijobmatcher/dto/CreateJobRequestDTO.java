package com.sakshi.aijobmatcher.dto;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateJobRequestDTO {

    private String jobTitle;
    private String company;
    private String description;
    private String location;
    private String salaryRange;
    private int experienceRequired;
    private String source;

}