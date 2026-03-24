package com.sakshi.aijobmatcher.dto;



import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class JobResponseDTO {

    private Long id;
    private String title;
    private String company;
    private String location;
    private String source;

}