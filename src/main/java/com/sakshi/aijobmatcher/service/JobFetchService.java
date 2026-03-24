package com.sakshi.aijobmatcher.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sakshi.aijobmatcher.dto.CreateJobRequestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class JobFetchService {

    private final RestTemplate restTemplate;
    private final JobService jobService;

    private static final String API_KEY = "e8d13cd486mshdebc2752c08c090p13ad26jsn24101bd957dd";

    public void fetchAndStoreJobs() {

        try {
            String url = "https://jsearch.p.rapidapi.com/search?query=backend developer india&page=1";

            HttpHeaders headers = new HttpHeaders();
            headers.set("X-RapidAPI-Key", API_KEY);
            headers.set("X-RapidAPI-Host", "jsearch.p.rapidapi.com");

            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            parseAndSave(response.getBody());
            System.out.println(response.getBody());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void parseAndSave(String jsonResponse) {

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(jsonResponse);

            JsonNode jobs = root.get("data");

            if (jobs == null) return;

            for (JsonNode jobNode : jobs) {

                String title = getText(jobNode, "job_title");
                String company = getText(jobNode, "employer_name");
                String description = getText(jobNode, "job_description");
                String location = getText(jobNode, "job_city");

                CreateJobRequestDTO dto = new CreateJobRequestDTO();
                dto.setJobTitle(title);
                dto.setCompany(company);
                dto.setDescription(description);
                dto.setLocation(location != null ? location : "India");
                dto.setSalaryRange("");
                dto.setExperienceRequired(0);
                dto.setSource("JSearch");

                jobService.createJob(dto);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getText(JsonNode node, String field) {
        return node.has(field) && !node.get(field).isNull()
                ? node.get(field).asText()
                : "";
    }
}