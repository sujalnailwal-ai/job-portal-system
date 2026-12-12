package com.example.service.impl;

import com.example.domain.AiShortListStatus;
import com.example.domain.ApplicationStatus;
import com.example.dto.response.ApplicationResponse;
import com.example.model.Application;
import com.example.payload.CompanyApplicationFilterRequest;
import com.example.payload.CreateApplicationRequest;
import com.example.payload.WithdrawApplicationRequest;
import com.example.repository.ApplicationRepository;
import com.example.repository.ApplicationSpecification;
import com.example.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private static final Set<ApplicationStatus> TERMINAL_STATUSES =
            EnumSet.of(ApplicationStatus.HIRED, ApplicationStatus.REJECTED, ApplicationStatus.WITHDRAWN);

    private final ApplicationRepository applicationRepository;

    @Override
    @Transactional
    public ApplicationResponse createApplication(Long candidateId, CreateApplicationRequest req) throws Exception {
        if (applicationRepository.existsByCandidateIdAndJobId(candidateId, req.getJobId())) {
            throw new Exception("You have already applied for this job");
        }


        Application application = Application.builder()
                .candidateId(candidateId)
                .jobId(req.getJobId())
                .companyId(req.getCompanyId())
                .employerId(req.getEmployerId())
                .resumeId(req.getResumeId())
                .status(ApplicationStatus.PENDING)
                .coverLetter(req.getCoverLetter())
                .expectedSalary(req.getExpectedSalary())
                .availableFrom(req.getAvailableFrom())
                .isStarred(false)
                .aiShortListStatus(AiShortListStatus.NO_SCREENED)
                .build();

        return toResponse(applicationRepository.save(application));
    }

    @Override
    public ApplicationResponse getApplicationById(Long id) throws Exception {
        return toResponse(getApplicationEntity(id));
    }

    @Override
    public List<ApplicationResponse> getMyApplications(Long candidateId) {
        return applicationRepository.findByCandidateId(candidateId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<ApplicationResponse> getApplicationsForCompany(Long userId, CompanyApplicationFilterRequest filter) {

        Sort sort = buildSort(filter.getSortBy());
        Long companyId = 1L;

        return applicationRepository.findAll(ApplicationSpecification.forCompanyWithFilter(
                companyId,
                filter.getJobId(),
                filter.getStatus(),
                filter.getIsStarred(),
                filter.getShortListStatus(),
                filter.getMinAiScore()

        ),sort).stream().map(this::toResponse).toList();
    }

    private Sort buildSort(String sortBy) {
        if("AI_SCORE_DESC".equals(sortBy)){
            return Sort.by(Sort.Order.desc("aiScore").with(Sort.NullHandling.NULLS_LAST));
        } else if ("AI_SCORE_ASC".equals(sortBy)) {
            return Sort.by(Sort.Order.asc("aiScore").with(Sort.NullHandling.NULLS_LAST));
        }
        return Sort.by(Sort.Direction.DESC,"appliedAt");
    }

    @Override
    public List<ApplicationResponse> getApplicationsForJob(Long jobId) {
        return applicationRepository.findByJobId(jobId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ApplicationResponse updateStatus(Long applicationId, Long employerId, ApplicationStatus status) throws Exception {
        Application application = applicationRepository.findByIdAndEmployerId(applicationId, employerId)
                .orElseThrow(() -> new Exception("Application not found"));
        if (application.getStatus() == ApplicationStatus.WITHDRAWN) {
            throw new Exception("Cannot update status of a withdrawn application");
        }

        if (status == ApplicationStatus.WITHDRAWN) {
            throw new Exception("Use withdraw application to withdraw this application");
        }

        application.setStatus(status);
        return toResponse(applicationRepository.save(application));
    }



    @Override
    @Transactional
    public ApplicationResponse withdrawApplication(Long applicationId, Long candidateId, WithdrawApplicationRequest req) throws Exception {
        Application application = applicationRepository.findByIdAndCandidateId(applicationId, candidateId)
                .orElseThrow(() -> new Exception("Application not found"));


        if (TERMINAL_STATUSES.contains(application.getStatus())) {
            throw new Exception("Cannot withdraw application in status " + application.getStatus());
        }

        application.setStatus(ApplicationStatus.WITHDRAWN);
        application.setWithdrawnAt(LocalDateTime.now());
        application.setWithdrawReason(req != null ? req.getReason() : null);
        return toResponse(applicationRepository.save(application));
    }



    @Override
    @Transactional
    public ApplicationResponse toggleStar(Long applicationId, Long employerId) throws Exception {
        Application application = applicationRepository.findByIdAndEmployerId(applicationId, employerId)
                .orElseThrow(() -> new Exception("Application not found"));


        application.setIsStarred(!Boolean.TRUE.equals(application.getIsStarred()));
        return toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional
    public void deleteApplication(Long applicationId, Long candidateId) throws Exception {
        Application application = applicationRepository.findByIdAndCandidateId(applicationId, candidateId)
                .orElseThrow(() -> new Exception("Application not found"));


        applicationRepository.delete(application);
    }

    @Override
    public Application getApplicationEntity(Long id) throws Exception {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new Exception("Application not found"));
    }

    private ApplicationResponse toResponse(Application application) {
        return ApplicationResponse.builder()
                .id(application.getId())
                .candidateId(application.getCandidateId())
                .jobId(application.getJobId())
                .companyId(application.getCompanyId())
                .employerId(application.getEmployerId())
                .resumeId(application.getResumeId())
                .status(application.getStatus())
                .coverLetter(application.getCoverLetter())
                .expectedSalary(application.getExpectedSalary())
                .availableFrom(application.getAvailableFrom())
                .isStarred(application.getIsStarred())
                .aiScore(application.getAiScore())
                .aiShortListStatus(application.getAiShortListStatus())
                .withdrawnAt(application.getWithdrawnAt())
                .withdrawReason(application.getWithdrawReason())
                .appliedAt(application.getAppliedAt())
                .updatedAt(application.getUpdatedAt())
                .build();
    }
}
