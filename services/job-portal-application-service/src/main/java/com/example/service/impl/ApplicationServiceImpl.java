package com.example.service.impl;

import com.example.client.AiServiceClient;
import com.example.client.CompanyServiceClient;
import com.example.client.JobServiceClient;
import com.example.client.ResumeServiceClient;
import com.example.domain.AiShortListStatus;
import com.example.domain.ApplicationStatus;
import com.example.domain.JobStatus;
import com.example.dto.response.ApplicationResponse;
import com.example.dto.response.CompanyResponse;
import com.example.dto.response.JobResponse;
import com.example.dto.response.ResumeResponse;
import com.example.model.Application;
import com.example.payload.CompanyApplicationFilterRequest;
import com.example.payload.CreateApplicationRequest;
import com.example.payload.WithdrawApplicationRequest;
import com.example.repository.ApplicationRepository;
import com.example.repository.ApplicationSpecification;
import com.example.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private static final Set<ApplicationStatus> TERMINAL_STATUSES =
            EnumSet.of(ApplicationStatus.HIRED, ApplicationStatus.REJECTED, ApplicationStatus.WITHDRAWN);

    private final ApplicationRepository applicationRepository;
    private final JobServiceClient jobServiceClient;
    private final CompanyServiceClient companyServiceClient;
    private final ResumeServiceClient resumeServiceClient;
    private final AiServiceClient aiServiceClient;

    @Override
    @Transactional
    public ApplicationResponse createApplication(Long candidateId, CreateApplicationRequest req) throws Exception {
        if (applicationRepository.existsByCandidateIdAndJobId(candidateId, req.getJobId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You have already applied for this job");
        }

        JobResponse job = jobServiceClient.getJobById(req.getJobId());
        if (job.getJobStatus() != JobStatus.OPEN || Boolean.FALSE.equals(job.getActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Job is not open for applications");
        }
        if (candidateId.equals(job.getEmployerId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Employers cannot apply to their own job");
        }
        if (job.getApplicationDeadline() != null && job.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Application deadline has passed");
        }

        ResumeResponse resume = resumeServiceClient.getResumeById(req.getResumeId(), candidateId);

        Long companyId = job.getCompany() != null && job.getCompany().getId() != null
                ? job.getCompany().getId()
                : req.getCompanyId();
        Long employerId = job.getEmployerId() != null ? job.getEmployerId() : req.getEmployerId();

        Optional<AiServiceClient.ScreeningResult> screening = aiServiceClient.screenApplication(job, resume);

        Application application = Application.builder()
                .candidateId(candidateId)
                .jobId(job.getId())
                .companyId(companyId)
                .employerId(employerId)
                .resumeId(resume.getId())
                .status(ApplicationStatus.PENDING)
                .coverLetter(req.getCoverLetter())
                .expectedSalary(req.getExpectedSalary())
                .availableFrom(req.getAvailableFrom())
                .isStarred(false)
                .aiScore(screening.map(AiServiceClient.ScreeningResult::getMatchScore).orElse(null))
                .aiShortListStatus(screening.map(AiServiceClient.ScreeningResult::getShortListStatus)
                        .orElse(AiShortListStatus.NOT_SCREENED))
                .build();

        try {
            return toResponse(applicationRepository.save(application));
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You have already applied for this job");
        }
    }

    @Override
    public ApplicationResponse getApplicationById(Long id, Long requesterId) throws Exception {
        Application application = getApplicationEntity(id);
        if (!application.getCandidateId().equals(requesterId) && !application.getEmployerId().equals(requesterId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to view this application");
        }
        return toResponse(application);
    }

    @Override
    public Page<ApplicationResponse> getMyApplications(Long candidateId, Pageable pageable) {
        return applicationRepository.findByCandidateId(candidateId, pageable)
                .map(this::toResponse);
    }

    @Override
    public Page<ApplicationResponse> getApplicationsForCompany(
            Long companyId,
            Long employerId,
            CompanyApplicationFilterRequest filter,
            Pageable pageable
    ) {
        CompanyResponse company = companyServiceClient.getCompanyById(companyId);
        if (!employerId.equals(company.getOwnerId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to view applications for this company");
        }

        Sort sort = buildSort(filter.getSortBy());
        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);

        return applicationRepository.findAll(ApplicationSpecification.forCompanyWithFilter(
                companyId,
                filter.getJobId(),
                filter.getStatus(),
                filter.getIsStarred(),
                filter.getShortListStatus(),
                filter.getMinAiScore()
        ), sortedPageable).map(this::toResponse);
    }

    private Sort buildSort(String sortBy) {
        if ("AI_SCORE_DESC".equals(sortBy)) {
            return Sort.by(Sort.Order.desc("aiScore").with(Sort.NullHandling.NULLS_LAST));
        } else if ("AI_SCORE_ASC".equals(sortBy)) {
            return Sort.by(Sort.Order.asc("aiScore").with(Sort.NullHandling.NULLS_LAST));
        }
        return Sort.by(Sort.Direction.DESC, "appliedAt");
    }

    @Override
    public Page<ApplicationResponse> getApplicationsForJob(Long jobId, Long employerId, Pageable pageable) {
        JobResponse job = jobServiceClient.getJobById(jobId);
        if (!employerId.equals(job.getEmployerId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to view applications for this job");
        }
        return applicationRepository.findByJobId(jobId, pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional
    public ApplicationResponse updateStatus(Long applicationId, Long employerId, ApplicationStatus status) throws Exception {
        Application application = applicationRepository.findByIdAndEmployerId(applicationId, employerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
        if (TERMINAL_STATUSES.contains(application.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Cannot update status of an application in terminal status " + application.getStatus());
        }

        if (status == ApplicationStatus.WITHDRAWN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Use withdraw application to withdraw this application");
        }

        application.setStatus(status);
        return toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional
    public ApplicationResponse withdrawApplication(Long applicationId, Long candidateId, WithdrawApplicationRequest req) throws Exception {
        Application application = applicationRepository.findByIdAndCandidateId(applicationId, candidateId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));

        if (TERMINAL_STATUSES.contains(application.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Cannot withdraw application in status " + application.getStatus());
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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));

        application.setIsStarred(!Boolean.TRUE.equals(application.getIsStarred()));
        return toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional
    public ApplicationResponse rescreenApplication(Long applicationId, Long employerId) throws Exception {
        Application application = applicationRepository.findByIdAndEmployerId(applicationId, employerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));

        JobResponse job = jobServiceClient.getJobById(application.getJobId());
        ResumeResponse resume = resumeServiceClient.getResumeById(application.getResumeId(), application.getCandidateId());

        Optional<AiServiceClient.ScreeningResult> screening = aiServiceClient.screenApplication(job, resume);
        if (screening.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI screening service did not return a result");
        }

        application.setAiScore(screening.get().getMatchScore());
        application.setAiShortListStatus(screening.get().getShortListStatus());
        return toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional
    public void deleteApplication(Long applicationId, Long candidateId) throws Exception {
        Application application = applicationRepository.findByIdAndCandidateId(applicationId, candidateId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));

        applicationRepository.delete(application);
    }

    @Override
    public Application getApplicationEntity(Long id) throws Exception {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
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
