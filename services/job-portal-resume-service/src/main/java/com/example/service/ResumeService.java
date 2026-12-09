package com.example.service;

import com.example.dto.PersonalInfoResponse;
import com.example.dto.response.ResumeResponse;
import com.example.model.Resume;
import com.example.payload.CreateResumeRequest;

import java.util.List;

public interface ResumeService {

    ResumeResponse createResume(Long candidateId, CreateResumeRequest resumeRequest);

    ResumeResponse getResumeById(Long resumeId,Long candidateId) throws Exception;

    List<ResumeResponse> getMyResumes(Long candidateId);

    ResumeResponse updatePersonalInfo(Long resumeId, Long candidateId, PersonalInfoResponse req) throws Exception;

    ResumeResponse updateSummary(Long resumeId, Long candidateId, String summary) throws Exception;

    ResumeResponse setDefault(Long resumeId, Long candidateId) throws Exception;

    void deleteResume(Long resumeId,Long candidateId) throws Exception;

    Resume getResumeEntityById(Long resumeId) throws Exception;

}
