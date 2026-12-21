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
import com.example.repository.ApplicationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceImplTest {

    @Mock
    private ApplicationRepository applicationRepository;
    @Mock
    private JobServiceClient jobServiceClient;
    @Mock
    private CompanyServiceClient companyServiceClient;
    @Mock
    private ResumeServiceClient resumeServiceClient;
    @Mock
    private AiServiceClient aiServiceClient;

    @InjectMocks
    private ApplicationServiceImpl applicationService;

    @Test
    void createApplication_persistsAiScoreAndUsesAuthoritativeJobIds() throws Exception {
        CreateApplicationRequest req = CreateApplicationRequest.builder()
                .jobId(10L)
                .companyId(999L)
                .employerId(888L)
                .resumeId(20L)
                .coverLetter("Excited to apply")
                .build();

        JobResponse job = JobResponse.builder()
                .id(10L)
                .company(CompanyResponse.builder().id(5L).build())
                .employerId(7L)
                .jobStatus(JobStatus.OPEN)
                .active(true)
                .build();
        ResumeResponse resume = ResumeResponse.builder().id(20L).candidateId(3L).build();
        AiServiceClient.ScreeningResult screening = new AiServiceClient.ScreeningResult(
                88, AiShortListStatus.AUTO_SHORTLISTED, "Strong match");

        when(applicationRepository.existsByCandidateIdAndJobId(3L, 10L)).thenReturn(false);
        when(jobServiceClient.getJobById(10L)).thenReturn(job);
        when(resumeServiceClient.getResumeById(20L, 3L)).thenReturn(resume);
        when(aiServiceClient.screenApplication(job, resume)).thenReturn(Optional.of(screening));
        when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> inv.getArgument(0));

        ApplicationResponse res = applicationService.createApplication(3L, req);

        assertEquals(5L, res.getCompanyId());
        assertEquals(7L, res.getEmployerId());
        assertEquals(88, res.getAiScore());
        assertEquals(AiShortListStatus.AUTO_SHORTLISTED, res.getAiShortListStatus());
    }

    @Test
    void createApplication_fallsBackToNotScreenedWhenAiUnavailable() throws Exception {
        CreateApplicationRequest req = CreateApplicationRequest.builder()
                .jobId(10L)
                .companyId(5L)
                .employerId(7L)
                .resumeId(20L)
                .build();

        JobResponse job = JobResponse.builder()
                .id(10L)
                .company(CompanyResponse.builder().id(5L).build())
                .employerId(7L)
                .jobStatus(JobStatus.OPEN)
                .active(true)
                .build();
        ResumeResponse resume = ResumeResponse.builder().id(20L).candidateId(3L).build();

        when(applicationRepository.existsByCandidateIdAndJobId(3L, 10L)).thenReturn(false);
        when(jobServiceClient.getJobById(10L)).thenReturn(job);
        when(resumeServiceClient.getResumeById(20L, 3L)).thenReturn(resume);
        when(aiServiceClient.screenApplication(job, resume)).thenReturn(Optional.empty());
        when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> inv.getArgument(0));

        ApplicationResponse res = applicationService.createApplication(3L, req);

        assertNull(res.getAiScore());
        assertEquals(AiShortListStatus.NOT_SCREENED, res.getAiShortListStatus());
    }

    @Test
    void createApplication_rejectsClosedJob() {
        CreateApplicationRequest req = CreateApplicationRequest.builder()
                .jobId(10L).companyId(5L).employerId(7L).resumeId(20L).build();
        JobResponse closedJob = JobResponse.builder()
                .id(10L).jobStatus(JobStatus.CLOSED).active(false).build();

        when(applicationRepository.existsByCandidateIdAndJobId(3L, 10L)).thenReturn(false);
        when(jobServiceClient.getJobById(10L)).thenReturn(closedJob);

        assertThrows(ResponseStatusException.class, () -> applicationService.createApplication(3L, req));
    }

    @Test
    void getApplicationsForCompany_enforcesCompanyOwnership() {
        CompanyResponse company = CompanyResponse.builder().id(42L).ownerId(99L).build();
        when(companyServiceClient.getCompanyById(42L)).thenReturn(company);

        assertThrows(ResponseStatusException.class, () ->
                applicationService.getApplicationsForCompany(42L, 77L, new CompanyApplicationFilterRequest(), PageRequest.of(0, 10)));
    }

    @Test
    @SuppressWarnings("unchecked")
    void getApplicationsForCompany_allowsOwner() {
        CompanyResponse company = CompanyResponse.builder().id(42L).ownerId(99L).build();
        when(companyServiceClient.getCompanyById(42L)).thenReturn(company);
        when(applicationRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(Page.empty());

        Page<ApplicationResponse> result =
                applicationService.getApplicationsForCompany(42L, 99L, new CompanyApplicationFilterRequest(), PageRequest.of(0, 10));

        assertEquals(0, result.getContent().size());
    }

    @Test
    void updateStatus_blocksTransitionFromTerminalStatus() {
        Application hired = Application.builder()
                .id(1L).employerId(7L).status(ApplicationStatus.HIRED).build();
        when(applicationRepository.findByIdAndEmployerId(1L, 7L)).thenReturn(Optional.of(hired));

        assertThrows(ResponseStatusException.class, () ->
                applicationService.updateStatus(1L, 7L, ApplicationStatus.PENDING));
    }

    @Test
    void rescreenApplication_usesCandidateIdForResumeLookupAndUpdatesScore() throws Exception {
        Application app = Application.builder()
                .id(1L).candidateId(3L).employerId(7L).jobId(10L).resumeId(20L)
                .status(ApplicationStatus.PENDING)
                .aiShortListStatus(AiShortListStatus.NOT_SCREENED)
                .build();
        JobResponse job = JobResponse.builder().id(10L).title("Java Dev").build();
        ResumeResponse resume = ResumeResponse.builder().id(20L).candidateId(3L).build();
        AiServiceClient.ScreeningResult screening = new AiServiceClient.ScreeningResult(
                74, AiShortListStatus.REVIEW_RECOMMENDED, "Good fit");

        when(applicationRepository.findByIdAndEmployerId(1L, 7L)).thenReturn(Optional.of(app));
        when(jobServiceClient.getJobById(10L)).thenReturn(job);
        when(resumeServiceClient.getResumeById(20L, 3L)).thenReturn(resume);
        when(aiServiceClient.screenApplication(job, resume)).thenReturn(Optional.of(screening));
        when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> inv.getArgument(0));

        ApplicationResponse res = applicationService.rescreenApplication(1L, 7L);

        assertEquals(74, res.getAiScore());
        assertEquals(AiShortListStatus.REVIEW_RECOMMENDED, res.getAiShortListStatus());
    }
}
