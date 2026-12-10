package com.example.repository;

import com.example.model.WorkExperience;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkExperienceRepository extends JpaRepository<WorkExperience,Long> {

    List<WorkExperience> findByResumeId(Long resumeId);

}
