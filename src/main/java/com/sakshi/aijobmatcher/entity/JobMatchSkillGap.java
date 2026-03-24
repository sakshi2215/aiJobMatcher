package com.sakshi.aijobmatcher.entity;

import com.sakshi.aijobmatcher.enums.SkillImportance;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "job_match_skill_gaps")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobMatchSkillGap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "job_match_id")
    private JobMatch jobMatch;

    @ManyToOne
    @JoinColumn(name = "skill_id")
    private Skill skill;

    @Enumerated(EnumType.STRING)
    private SkillImportance importance;
}