package com.example.service.impl;

import com.example.dto.WorkExperienceResponse;
import com.example.payload.AddWorkExperience;
import com.example.service.WorkExperienceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class WorkExperienceServiceImpl implements WorkExperienceService {
    @Override
    public WorkExperienceResponse addWorkExperience(Long resumeId, Long candidateId, AddWorkExperience req) {
        return null;
    }

    @Override
    public List<WorkExperienceResponse> getWorkExperiences(Long resumeId) {
        return List.of();
    }

    @Override
    public WorkExperienceResponse updateWorkExperience(Long resumeId, Long workExperienceId, AddWorkExperience req) {
        return null;
    }

    @Override
    public void deleteWorkExperience(Long resumeId, Long workExperienceId, Long candidateId) {

    }
}
