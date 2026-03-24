package com.sakshi.aijobmatcher.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "learning_resources",
        uniqueConstraints = @UniqueConstraint(columnNames = {"url"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningResource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "skill_id")
    private Skill skill;

    private String title;

    private String platform; // Coursera, YouTube,latform
    private String url;
    private String type;
    private boolean isFree;

    private String difficulty;

    private Integer durationHours;

    private LocalDateTime createdAt;
}
