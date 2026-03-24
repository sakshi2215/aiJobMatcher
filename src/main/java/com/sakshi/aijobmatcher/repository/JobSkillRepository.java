package com.sakshi.aijobmatcher.repository;

import com.sakshi.aijobmatcher.entity.JobSkills;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobSkillRepository extends JpaRepository<JobSkills, Long> {
    List<JobSkills> findByJobId(Long jobId);
}
