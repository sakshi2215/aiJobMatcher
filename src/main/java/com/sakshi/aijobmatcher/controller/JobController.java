package com.sakshi.aijobmatcher.controller;

import com.sakshi.aijobmatcher.dto.JobMatchSummaryDTO;
import com.sakshi.aijobmatcher.entity.Job;
import com.sakshi.aijobmatcher.repository.JobRepository;
import com.sakshi.aijobmatcher.service.JobFetchService;
import com.sakshi.aijobmatcher.service.JobMatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobRepository jobRepository;
    private final JobMatchService jobMatchService;
    private final JobFetchService jobFetchService;

    @GetMapping
    public List<Job> getJobs() {
        List<Job> jobs= jobRepository.findAll();
        System.out.println(jobs);
        return jobs;
    }
    @GetMapping("match/all")
    public JobMatchSummaryDTO matchAll(@RequestParam Long userId) {
        return jobMatchService.matchAllJobs(userId);
    }
    @GetMapping("/fetch")
    public String fetchJobs() {
        jobFetchService.fetchAndStoreJobs();
        return "Jobs fetched successfully!";
    }

}
