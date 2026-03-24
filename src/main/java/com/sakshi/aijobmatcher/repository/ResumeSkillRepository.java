package com.sakshi.aijobmatcher.repository;

import com.sakshi.aijobmatcher.entity.ResumeSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ResumeSkillRepository extends JpaRepository<ResumeSkill, Long> {
    List<ResumeSkill> findByResumeUserId(Long userId);

    List<ResumeSkill> findByResumeId(Long resumeId);
}
