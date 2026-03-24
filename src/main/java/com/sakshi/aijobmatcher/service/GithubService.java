package com.sakshi.aijobmatcher.service;

import com.sakshi.aijobmatcher.entity.LearningResource;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GithubService {

    private final RestTemplate restTemplate;

    public List<LearningResource> fetchFromGithub(String skill) {

        String url = "https://api.github.com/search/repositories?q=awesome+" + skill;

        ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);

        List<Map> items = (List<Map>) response.getBody().get("items");

        List<LearningResource> resources = new ArrayList<>();

        for (Map item : items) {

            String name = (String) item.get("name");
            String repoUrl = (String) item.get("html_url");

            resources.add(
                    LearningResource.builder()
                            .title(name)
                            .url(repoUrl)
                            .platform("GitHub")
                            .type("REPO")
                            .isFree(true)
                            .build()
            );
        }

        return resources;
    }
}
