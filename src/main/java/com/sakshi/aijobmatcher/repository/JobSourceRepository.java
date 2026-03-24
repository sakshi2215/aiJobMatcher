package com.sakshi.aijobmatcher.repository;

import com.sakshi.aijobmatcher.entity.JobSource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JobSourceRepository extends JpaRepository<JobSource, Integer> {


    Optional<JobSource> findByName(String source);
}
