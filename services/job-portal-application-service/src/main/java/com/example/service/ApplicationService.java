package com.example.service;

import com.example.domain.ApplicationStatus;
import com.example.dto.response.ApplicationResponse;
import com.example.model.Application;
import com.example.payload.CompanyApplicationFilterRequest;
import com.example.payload.CreateApplicationRequest;
import com.example.payload.WithdrawApplicationRequest;

import java.util.List;

public interface ApplicationService {

    ApplicationResponse createApplication(Long candidateId, CreateApplicationRequest req) throws Exception;
    ApplicationResponse getApplicationById(Long id, Long requesterId) throws Exception;
    List<ApplicationResponse> getMyApplications(Long candidateId);
    List<ApplicationResponse> getApplicationsForCompany(Long companyId, Long employerId, CompanyApplicationFilterRequest req);
    List<ApplicationResponse> getApplicationsForJob(Long jobId, Long employerId);
    ApplicationResponse updateStatus(Long applicationId, Long employerId, ApplicationStatus status) throws Exception;
    ApplicationResponse withdrawApplication(Long applicationId, Long candidateId, WithdrawApplicationRequest req) throws Exception;
    ApplicationResponse toggleStar(Long applicationId, Long employerId) throws Exception;
    ApplicationResponse rescreenApplication(Long applicationId, Long employerId) throws Exception;
    void deleteApplication(Long applicationId, Long candidateId) throws Exception;
    Application getApplicationEntity(Long id) throws Exception;

}
