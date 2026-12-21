package com.example.service;

import com.example.domain.ApplicationStatus;
import com.example.dto.response.ApplicationResponse;
import com.example.model.Application;
import com.example.payload.CompanyApplicationFilterRequest;
import com.example.payload.CreateApplicationRequest;
import com.example.payload.WithdrawApplicationRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ApplicationService {

    ApplicationResponse createApplication(Long candidateId, CreateApplicationRequest req) throws Exception;
    ApplicationResponse getApplicationById(Long id, Long requesterId) throws Exception;
    Page<ApplicationResponse> getMyApplications(Long candidateId, Pageable pageable);
    Page<ApplicationResponse> getApplicationsForCompany(Long companyId, Long employerId, CompanyApplicationFilterRequest req, Pageable pageable);
    Page<ApplicationResponse> getApplicationsForJob(Long jobId, Long employerId, Pageable pageable);
    ApplicationResponse updateStatus(Long applicationId, Long employerId, ApplicationStatus status) throws Exception;
    ApplicationResponse withdrawApplication(Long applicationId, Long candidateId, WithdrawApplicationRequest req) throws Exception;
    ApplicationResponse toggleStar(Long applicationId, Long employerId) throws Exception;
    ApplicationResponse rescreenApplication(Long applicationId, Long employerId) throws Exception;
    void deleteApplication(Long applicationId, Long candidateId) throws Exception;
    Application getApplicationEntity(Long id) throws Exception;

}
