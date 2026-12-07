package com.example.service;

import com.example.dto.response.JobSkillResponse;
import com.example.model.JobSkill;
import com.example.payload.JobSkillRequest;

import java.util.List;
import java.util.Set;

public interface JobSkillService {
    JobSkillResponse createSkill(JobSkillRequest req) throws Exception;
    List<JobSkillResponse> getAllSkills();
    JobSkillResponse getSkillById(Long id) throws Exception;
    JobSkillResponse updateSkill(Long id,JobSkillRequest req) throws Exception;
    void deleteSkill(Long id) throws Exception;
    Set<JobSkill> getSkillsByIds(Set<Long> ids);
}
