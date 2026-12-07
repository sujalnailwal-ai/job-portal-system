package com.example.repository;

import com.example.model.JobSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobSkillRepository extends JpaRepository<JobSkill,Long> {

    List<JobSkill>findByActiveTrue();

    boolean existsBySlug(String slug);

    boolean existsByName(String name);
}
