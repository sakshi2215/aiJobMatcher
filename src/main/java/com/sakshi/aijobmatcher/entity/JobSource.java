package com.sakshi.aijobmatcher.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "job_sources")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobSource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String apiUrl;

    private String type; // API / SCRAPER

    private Boolean active;

    private LocalDateTime lastFetchTime;

    private LocalDateTime createdAt;
}


/*
* more metadata:

API URL
scraping method
rate limits
whether the source is active
last fetch time*/