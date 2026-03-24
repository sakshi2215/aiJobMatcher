package com.sakshi.aijobmatcher.service;
import com.sakshi.aijobmatcher.entity.LearningResource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class RoadmapService {

    private static final Map<String, List<String>> ROADMAPS = Map.of(

            "backend", List.of(
                    "Internet Basics",
                    "HTTP/HTTPS",
                    "Java",
                    "Spring Boot",
                    "Databases",
                    "REST APIs",
                    "Authentication",
                    "Docker",
                    "CI/CD",
                    "System Design"
            ),

            "frontend", List.of(
                    "HTML",
                    "CSS",
                    "JavaScript",
                    "React",
                    "State Management",
                    "Performance Optimization"
            ),

            "devops", List.of(
                    "Linux",
                    "Networking",
                    "Docker",
                    "Kubernetes",
                    "CI/CD",
                    "Cloud (AWS)"
            )
    );

    // 🔥 NEW: Skill → Role Mapping
    private static final Map<String, String> SKILL_TO_ROLE = Map.ofEntries(
            Map.entry("java", "backend"),
            Map.entry("spring", "backend"),
            Map.entry("spring boot", "backend"),
            Map.entry("node", "backend"),
            Map.entry("node.js", "backend"),
            Map.entry("django", "backend"),

            Map.entry("react", "frontend"),
            Map.entry("angular", "frontend"),
            Map.entry("javascript", "frontend"),
            Map.entry("html", "frontend"),
            Map.entry("css", "frontend"),

            Map.entry("docker", "devops"),
            Map.entry("kubernetes", "devops"),
            Map.entry("aws", "devops"),
            Map.entry("ci/cd", "devops")
    );


    public List<LearningResource> getRoadmapResources(String skill) {

        List<LearningResource> resources = new ArrayList<>();

        String role = detectRole(skill.toLowerCase());

        if (role != null) {
            resources.add(create(
                    capitalize(role) + " Roadmap",
                    "https://roadmap.sh/" + role
            ));
        }

        return resources;
    }


    private String detectRole(String skill) {

        for (String key : SKILL_TO_ROLE.keySet()) {
            if (skill.contains(key)) {
                return SKILL_TO_ROLE.get(key);
            }
        }

        return null;
    }

    private LearningResource create(String title, String url) {
        return LearningResource.builder()
                .title(title)
                .url(url)
                .platform("Roadmap.sh")
                .type("ROADMAP")
                .isFree(true)
                .build();
    }

    public List<String> getRoadmapTopics(String role) {
        return ROADMAPS.getOrDefault(role.toLowerCase(), List.of());
    }

    private String capitalize(String str) {
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}