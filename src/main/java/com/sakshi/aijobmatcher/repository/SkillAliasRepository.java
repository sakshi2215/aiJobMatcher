package com.sakshi.aijobmatcher.repository;

import com.sakshi.aijobmatcher.entity.SkillAlias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SkillAliasRepository extends JpaRepository<SkillAlias, Long> {

    /**
     * Look up a SkillAlias (and therefore its parent Skill) by alias string,
     * case-insensitively. Used during skill matching when an exact skill name
     * match is not found.
     */
    Optional<SkillAlias> findByAliasIgnoreCase(String alias);
}
