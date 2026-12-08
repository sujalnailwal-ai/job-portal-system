package com.example.service;

import com.example.dto.response.ResumeResponse;

public interface ResumeService {

    ResumeResponse createResume(Long candidateId, CreateResumeRequest resumeRequest);


}
