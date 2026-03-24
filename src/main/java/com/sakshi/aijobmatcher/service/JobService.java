package com.sakshi.aijobmatcher.service;

import com.sakshi.aijobmatcher.dto.CreateJobRequestDTO;
import com.sakshi.aijobmatcher.dto.JobResponseDTO;
import com.sakshi.aijobmatcher.entity.*;
import com.sakshi.aijobmatcher.enums.SkillImportance;
import com.sakshi.aijobmatcher.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final SkillRepository skillRepository;
    private final JobSkillRepository jobSkillsRepository;
    private final JobSourceRepository jobSourceRepository;


    public JobResponseDTO createJob(CreateJobRequestDTO dto) {

        //  Generate Hash (avoid duplicates)
        String hash = generateHash(dto.getJobTitle() + dto.getCompany());

        if (jobRepository.existsByJobHash(hash)) {
            return null;
        }


        JobSource source = jobSourceRepository
                .findByName(dto.getSource())
                .orElseGet(() -> jobSourceRepository.save(
                        JobSource.builder().name(dto.getSource()).build()
                ));


        Job job = Job.builder()
                .jobName(dto.getCompany()) // company
                .jobTitle(dto.getJobTitle())
                .jobDescription(dto.getDescription())
                .location(dto.getLocation())
                .salaryRange(dto.getSalaryRange())
                .experiencedRequired(dto.getExperienceRequired())
                .postedDate(LocalDateTime.now())
                .jobHash(hash)
                .source(source)
                .build();

        Job savedJob = jobRepository.save(job);


        extractAndSaveJobSkills(savedJob);

        return mapToResponse(savedJob);
    }

    // -------------------------------
    // SKILL EXTRACTION
    // -------------------------------
    private void extractAndSaveJobSkills(Job job) {

        String text = job.getJobDescription().toLowerCase();

        List<Skill> skills = skillRepository.findAll();

        Set<Long> added = new HashSet<>();

        for (Skill skill : skills) {

            String skillName = skill.getName().toLowerCase();

            if (text.contains(skillName)) {

                if (!added.contains(skill.getId())) {

                    JobSkills js = JobSkills.builder()
                            .job(job)
                            .skill(skill)
                            .importance(determineImportance(skillName, text))
                            .build();

                    jobSkillsRepository.save(js);
                    added.add(skill.getId());
                }
            }
        }
    }

    // -------------------------------
    // IMPORTANCE LOGIC
    // -------------------------------
    private SkillImportance determineImportance(String skill, String text) {

        if (text.contains("must have " + skill) ||
                text.contains("required " + skill) ||
                text.contains(skill + " is required")) {

            return SkillImportance.REQUIRED;
        }

        return SkillImportance.PREFERRED;
    }

    // -------------------------------
    // HASH GENERATOR
    // -------------------------------
    private String generateHash(String input) {

        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes());

            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }

            return sb.toString();

        } catch (Exception e) {
            throw new RuntimeException("Hash generation failed");
        }
    }

    // -------------------------------
    // RESPONSE MAPPER
    // -------------------------------
    private JobResponseDTO mapToResponse(Job job) {

        return JobResponseDTO.builder()
                .id((long) job.getId())
                .title(job.getJobTitle())
                .company(job.getJobName())
                .location(job.getLocation())
                .source(job.getSource().getName())
                .build();
    }
}