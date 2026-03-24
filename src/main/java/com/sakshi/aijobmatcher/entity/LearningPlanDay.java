package com.sakshi.aijobmatcher.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "learning_plan_days")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningPlanDay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "learning_plan_id")
    private LearningPlan learningPlan;

    private Integer dayNumber;

    @ManyToOne
    @JoinColumn(name = "resource_id")
    private LearningResource resource;

    private Boolean completed;
}
