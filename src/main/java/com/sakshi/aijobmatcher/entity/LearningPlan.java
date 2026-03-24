package com.sakshi.aijobmatcher.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "learning_plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "plan_days")
    private Integer planDays;

    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "learningPlan", cascade = CascadeType.ALL)
    private List<LearningPlanDay> days;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}