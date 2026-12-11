package com.example.repository;

import com.example.model.ResumeSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResumeSkillRepository extends JpaRepository<ResumeSkill,Long> {
    List<ResumeSkill> findByResumeIdOrderByDisplayOrderAsc(Long resumeId);
}
