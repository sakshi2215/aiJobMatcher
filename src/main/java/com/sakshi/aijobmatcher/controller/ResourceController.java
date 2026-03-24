package com.sakshi.aijobmatcher.controller;

import com.sakshi.aijobmatcher.entity.LearningResource;
import com.sakshi.aijobmatcher.service.ResourceAggregatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/resources")
@RequiredArgsConstructor
public class ResourceController {

    private final ResourceAggregatorService aggregatorService;

    @GetMapping
    public ResponseEntity<List<LearningResource>> fetch(@RequestParam String skill) {
        return ResponseEntity.ok(
                aggregatorService.fetchAllResources(skill)
        );
    }
}