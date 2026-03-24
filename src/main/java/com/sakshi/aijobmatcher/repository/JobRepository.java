package com.sakshi.aijobmatcher.repository;

import com.sakshi.aijobmatcher.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    Optional<Job> findByJobHash(String jobHash);

    List<Job> findByLocation(String location);

    boolean existsByJobHash(String jobHash);



}
