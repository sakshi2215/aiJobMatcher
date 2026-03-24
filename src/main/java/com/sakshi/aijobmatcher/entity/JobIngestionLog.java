package com.sakshi.aijobmatcher.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "job_ingestion_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobIngestionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "source_id")
    private JobSource source;

    private Integer jobsFetched;

    private Integer jobsSaved;

    private String status;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    private LocalDateTime runTime;

    private LocalDateTime createdAt;
}
/*
to track:
Did ingestion run?
How many jobs fetched?
Did it fail?
From which source?
*/