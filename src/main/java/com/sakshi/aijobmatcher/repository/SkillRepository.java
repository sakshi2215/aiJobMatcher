package com.sakshi.aijobmatcher.repository;

import com.sakshi.aijobmatcher.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    Optional<Skill> findByNameIgnoreCase(String name);
    List<Skill> findAllById(Iterable<Long> ids);

}
