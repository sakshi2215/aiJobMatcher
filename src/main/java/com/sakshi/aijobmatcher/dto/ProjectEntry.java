package com.sakshi.aijobmatcher.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ProjectEntry {
    private String name;
    private String technologies;
    private List<String> descriptions = new ArrayList<>();

}
