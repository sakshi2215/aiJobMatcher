package com.sakshi.aijobmatcher.service;

import com.sakshi.aijobmatcher.entity.LearningResource;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GoogleSearchService {

    private final RestTemplate restTemplate;

    @Value("${serp.api.key}")
    private String apiKey;

    public List<LearningResource> search(String skill) {

        String url = "https://serpapi.com/search.json?q="
                + skill + "+free+tutorial&api_key=" + apiKey;

        ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);

        List<Map<String, Object>> results =
                (List<Map<String, Object>>) response.getBody().get("organic_results");

        List<LearningResource> resources = new ArrayList<>();

        for (Map<String, Object> result : results) {

            String title = (String) result.get("title");
            String link = (String) result.get("link");

            resources.add(
                    LearningResource.builder()
                            .title(title)
                            .url(link)
                            .platform("Web")
                            .type("ARTICLE")
                            .isFree(true)
                            .build()
            );
        }

        return resources;
    }
}