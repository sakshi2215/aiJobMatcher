package com.sakshi.aijobmatcher.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "skill_aliases")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkillAlias {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String alias;

    @ManyToOne
    @JoinColumn(name = "skill_id")
    private Skill skill;
}
