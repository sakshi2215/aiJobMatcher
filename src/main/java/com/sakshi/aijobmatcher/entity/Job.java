package com.sakshi.aijobmatcher.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "jobs", indexes = {
        @Index(name = "idx_job_hash", columnList = "jobHash"),
        @Index(name = "idx_job_location", columnList = "location")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "job_title", length = 255, nullable = false)
    private String jobTitle;

    @Column(name ="job_name", length = 255, nullable = false)
    private String jobName;

    @Column(columnDefinition = "TEXT", name = "job_description")
    private String jobDescription;

    @Column(name = "location", length = 100, nullable = false)
    private String location;

    @Column(name = "salary_range" , nullable = false)
    private String salaryRange;

    @Column(name = "experienced_required", nullable = false)
    private int experiencedRequired;

    @ManyToOne
    @JoinColumn(name = "source_id")
    private JobSource source;

    @Column(name = "posted_date", nullable = false)
    private LocalDateTime postedDate;

    @Column(name = "job_hash", nullable = false, unique = true)
    private String jobHash;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL)
    private Set<JobSkills>jobSkills;

    @PrePersist
    public void prePersist() {
        this.createdDate = LocalDateTime.now();
    }

}
