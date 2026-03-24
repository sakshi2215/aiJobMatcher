package com.sakshi.aijobmatcher.service;

import com.sakshi.aijobmatcher.entity.LearningResource;
import com.sakshi.aijobmatcher.entity.Skill;
import com.sakshi.aijobmatcher.repository.LearningResourceRepository;
import com.sakshi.aijobmatcher.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ResourceAggregatorService {

    private final YoutubeService youTubeService;
    private final GithubService githubService;
    private final GoogleSearchService googleSearchService;
    private final RoadmapService roadmapService;
    private final LearningResourceRepository learningResourceRepository;
    private final SkillRepository skillRepository;

    public List<LearningResource> fetchAllResources(String skillName) {

        Skill skill = skillRepository.findByNameIgnoreCase(skillName)
                .orElseThrow();

        //STEP 1: CHECK DB FIRST
        List<LearningResource> existing =
                learningResourceRepository.findBySkillNameIgnoreCase(skillName);

        if (!existing.isEmpty()) {
            System.out.println(" Returning from DB (cache)");
            return existing.stream()
                    .limit(10)
                    .toList();
        }

        // NOT FOUND → FETCH FROM APIs
        System.out.println("🔥 Fetching from APIs");

        List<LearningResource> all = new ArrayList<>();

        all.addAll(youTubeService.fetchFreeCourses(skillName));
        all.addAll(githubService.fetchFromGithub(skillName));
       // all.addAll(googleSearchService.search(skillName));
        all.addAll(roadmapService.getRoadmapResources(skillName));

        //remove duplicates
        Map<String, LearningResource> unique = new HashMap<>();
        for (LearningResource r : all) {
            unique.put(r.getUrl(), r);
        }

        List<LearningResource> finalList = new ArrayList<>(unique.values());

        finalList.forEach(r -> r.setSkill(skill));

        learningResourceRepository.saveAll(finalList);

        return finalList.stream().limit(10).toList();
    }
}
