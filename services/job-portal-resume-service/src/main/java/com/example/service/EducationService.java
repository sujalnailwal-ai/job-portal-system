package com.example.service;

import com.example.dto.response.EducationResponse;
import com.example.payload.AddEducationRequest;

import java.util.List;

public interface EducationService {
    EducationResponse addEducation(Long resumeId, Long candidateId, AddEducationRequest req) throws Exception;
    List<EducationResponse> getEducations(Long resumeId);
    EducationResponse updateEducation(Long educationId,Long resumeId,Long candidateId,AddEducationRequest req) throws Exception;
    void deleteEducation(Long educationId,Long resumeId,Long candidateId) throws Exception;
}
