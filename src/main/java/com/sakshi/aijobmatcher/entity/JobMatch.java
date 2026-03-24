package com.sakshi.aijobmatcher.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "job_matches")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobMatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "job_id")
    private Job job;

    private Double matchScore;

    @OneToMany(mappedBy = "jobMatch", cascade = CascadeType.ALL)
    private List<JobMatchSkillGap> skillGaps;

    private LocalDateTime createdAt;

}
