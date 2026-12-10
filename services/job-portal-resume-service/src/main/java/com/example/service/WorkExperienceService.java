package com.example.service;

import com.example.dto.WorkExperienceResponse;
import com.example.payload.AddWorkExperience;

import java.util.List;

public interface WorkExperienceService {

    WorkExperienceResponse addWorkExperience(Long resumeId, Long candidateId, AddWorkExperience req);
    List<WorkExperienceResponse> getWorkExperiences(Long resumeId);
    WorkExperienceResponse updateWorkExperience(Long resumeId,Long workExperienceId,AddWorkExperience req);
    void deleteWorkExperience(Long resumeId,Long workExperienceId,Long candidateId);

}
