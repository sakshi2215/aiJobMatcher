package com.sakshi.aijobmatcher.repository;

import com.sakshi.aijobmatcher.entity.JobMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface JobMatchRepository extends JpaRepository<JobMatch, Long> {

    List<JobMatch> findByUserId(Long userId);
    List<JobMatch> findByUserIdOrderByMatchScoreDesc(Long userId);

}
