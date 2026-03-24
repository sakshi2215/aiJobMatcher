package com.sakshi.aijobmatcher.service;

import com.sakshi.aijobmatcher.dto.JobMatchSummaryDTO;
import com.sakshi.aijobmatcher.dto.MatchResponseDTO;
import com.sakshi.aijobmatcher.entity.*;
import com.sakshi.aijobmatcher.enums.SkillImportance;
import com.sakshi.aijobmatcher.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobMatchService {

    private final ResumeSkillRepository resumeSkillRepository;
    private final JobSkillRepository jobSkillsRepository;
    private final JobRepository jobRepository;
    private final ResumeRepository resumeRepository;
    private final JobMatchRepository jobMatchRepository;
    private final JobMatchSkillGapRepository jobMatchSkillGapRepository;

    public JobMatchSummaryDTO matchAllJobs(Long userId) {

        // 1. Get user skills
        Resume activeResume = resumeRepository
                .findByUserIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new RuntimeException("No active resume found"));

        Set<Long> resumeSkillIds = resumeSkillRepository
                .findByResumeId(activeResume.getId())
                .stream()
                .map(rs -> rs.getSkill().getId())
                .collect(Collectors.toSet());

        List<Job> jobs = jobRepository.findAll();

        List<MatchResponseDTO> results = new ArrayList<>();

        // NEW: global unique missing skills
        Set<String> uniqueMissingSkills = new HashSet<>();

        for (Job job : jobs) {

            List<JobSkills> jobSkills = jobSkillsRepository.findByJobId((long) job.getId());

            if (jobSkills.isEmpty()) continue;

            double totalWeight = 0;
            double matchedWeight = 0;

            List<JobMatchSkillGap> gaps = new ArrayList<>();

            List<String> matchedSkills = new ArrayList<>();
            List<String> missingRequired = new ArrayList<>();
            List<String> missingPreferred = new ArrayList<>();

            // 2️ Matching Logic
            for (JobSkills js : jobSkills) {

                Long skillId = js.getSkill().getId();
                String skillName = js.getSkill().getName();

                double weight = js.getImportance() == SkillImportance.REQUIRED ? 2 : 1;

                totalWeight += weight;

                if (resumeSkillIds.contains(skillId)) {

                    matchedWeight += weight;
                    matchedSkills.add(skillName);

                } else {

                    if (js.getImportance() == SkillImportance.REQUIRED) {
                        missingRequired.add(skillName);
                    } else {
                        missingPreferred.add(skillName);
                    }

                    gaps.add(JobMatchSkillGap.builder()
                            .skill(js.getSkill())
                            .importance(js.getImportance())
                            .build());
                }
            }

            double score = (matchedWeight / totalWeight) * 100;

            // 3. Save JobMatch
            JobMatch jobMatch = JobMatch.builder()
                    .user(User.builder().id(userId).build())
                    .job(job)
                    .matchScore(score)
                    .createdAt(LocalDateTime.now())
                    .build();

            JobMatch savedMatch = jobMatchRepository.save(jobMatch);

            // 4. Attach jobMatch to gaps
            gaps.forEach(g -> g.setJobMatch(savedMatch));
            jobMatchSkillGapRepository.saveAll(gaps);

            // ADD TO GLOBAL UNIQUE LIST
            uniqueMissingSkills.addAll(missingRequired);
            uniqueMissingSkills.addAll(missingPreferred);

            // 5 Build DTO
            MatchResponseDTO dto = MatchResponseDTO.builder()
                    .jobTitle(job.getJobTitle())
                    .company(job.getJobName())
                    .location(job.getLocation())
                    .matchScore(score)
                    .matchedSkills(matchedSkills)
                    .missingRequiredSkills(missingRequired)
                    .missingPreferredSkills(missingPreferred)
                    .build();

            results.add(dto);
        }

        // 6 Sort results
        List<MatchResponseDTO> sortedResults = results.stream()
                .sorted(Comparator.comparing(MatchResponseDTO::getMatchScore).reversed())
                .toList();

        // 7 Convert Set → List
        List<String> uniqueMissingSkillsList = new ArrayList<>(uniqueMissingSkills);

        // 8 Return final response
        return JobMatchSummaryDTO.builder()
                .jobs(sortedResults)
                .uniqueMissingSkills(uniqueMissingSkillsList)
                .build();
    }
}