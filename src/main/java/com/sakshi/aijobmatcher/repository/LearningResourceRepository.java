package com.sakshi.aijobmatcher.repository;

import com.sakshi.aijobmatcher.entity.LearningResource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LearningResourceRepository extends JpaRepository<LearningResource, Integer> {
    List<LearningResource> findBySkillNameIgnoreCase(String skillName);

    Optional<LearningResource> findByUrl(String url);
}
