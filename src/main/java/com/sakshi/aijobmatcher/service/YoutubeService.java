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
public class YoutubeService {

    private final RestTemplate restTemplate;

    @Value("${youtube.api.key}")
    private String apiKey;

    public List<LearningResource> fetchFreeCourses(String skill) {

        String url = "https://www.googleapis.com/youtube/v3/search"
                + "?part=snippet"
                + "&q=" + skill + "+full+course"
                + "&type=video"
                + "&maxResults=10"
                + "&key=" + apiKey;

        ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);

        List<Map<String, Object>> items =
                (List<Map<String, Object>>) response.getBody().get("items");

        List<LearningResource> resources = new ArrayList<>();

        for (Map<String, Object> item : items) {

            Map<String, Object> id = (Map<String, Object>) item.get("id");
            Map<String, Object> snippet = (Map<String, Object>) item.get("snippet");

            String videoId = (String) id.get("videoId");
            String title = (String) snippet.get("title");

            String videoUrl = "https://www.youtube.com/watch?v=" + videoId;

            resources.add(
                    LearningResource.builder()
                            .title(title)
                            .url(videoUrl)
                            .platform("YouTube")
                            .type("VIDEO")
                            .isFree(true)
                            .build()
            );
        }

        return resources;
    }
}