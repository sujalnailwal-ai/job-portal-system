package com.example.service.impl;

import com.example.client.CompanyServiceClient;
import com.example.domain.ExperienceLevel;
import com.example.domain.JobStatus;
import com.example.domain.JobType;
import com.example.domain.WorkMode;
import com.example.dto.request.JobRequest;
import com.example.dto.response.CompanyResponse;
import com.example.dto.response.JobResponse;
import com.example.model.Job;
import com.example.model.JobCategory;
import com.example.repository.JobRepository;
import com.example.service.JobCategoryService;
import com.example.service.JobSkillService;
import com.example.service.JobTagService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobServiceImplTest {

    @Mock
    private JobRepository jobRepository;
    @Mock
    private JobCategoryService jobCategoryService;
    @Mock
    private JobSkillService jobSkillService;
    @Mock
    private JobTagService jobTagService;
    @Mock
    private CompanyServiceClient companyServiceClient;

    @InjectMocks
    private JobServiceImpl jobService;

    @Test
    void createJob_resolvesCompanyIdFromCompanyServiceAndEnrichesResponse() throws Exception {
        JobRequest req = new JobRequest();
        req.setTitle("Java Developer");
        req.setDescription("Build APIs");
        req.setRequirements("Java 21");
        req.setCategoryId(3L);
        req.setJobType(JobType.FULL_TIME);
        req.setWorkMode(WorkMode.REMOTE);
        req.setExperienceLevel(ExperienceLevel.MID_LEVEL);

        CompanyResponse company = CompanyResponse.builder().id(42L).name("Acme Corp").build();
        JobCategory category = JobCategory.builder().id(3L).name("Engineering").build();

        when(jobCategoryService.getCategoryEntityById(3L)).thenReturn(category);
        when(companyServiceClient.getMyCompany(7L)).thenReturn(company);
        when(companyServiceClient.getCompanyByIdOrStub(42L)).thenReturn(company);
        when(jobRepository.save(any(Job.class))).thenAnswer(inv -> {
            Job job = inv.getArgument(0);
            job.setId(100L);
            return job;
        });

        JobResponse res = jobService.createJob(7L, req);

        assertEquals(42L, res.getCompany().getId());
        assertEquals("Acme Corp", res.getCompany().getName());
        assertEquals(7L, res.getEmployerId());
    }

    @Test
    void publishJob_rejectsClosedJobWithClearMessage() {
        Job closedJob = Job.builder().id(5L).employerId(7L).jobStatus(JobStatus.CLOSED).build();
        when(jobRepository.findById(5L)).thenReturn(Optional.of(closedJob));

        Exception ex = assertThrows(Exception.class, () -> jobService.publishJob(5L, 7L));
        assertEquals("Job is closed or expired", ex.getMessage());
    }

    @Test
    void getJobsByCompany_fetchesCompanyOnlyOnce() {
        Job job1 = Job.builder().id(1L).companyId(42L).employerId(7L).title("Role 1").build();
        Job job2 = Job.builder().id(2L).companyId(42L).employerId(7L).title("Role 2").build();
        CompanyResponse company = CompanyResponse.builder().id(42L).name("Acme Corp").build();

        Pageable pageable = PageRequest.of(0, 10);
        when(jobRepository.findByCompanyId(42L, pageable)).thenReturn(new PageImpl<>(List.of(job1, job2), pageable, 2));
        when(companyServiceClient.getCompanyByIdOrStub(42L)).thenReturn(company);

        Page<JobResponse> results = jobService.getJobsByCompany(42L, pageable);

        assertEquals(2, results.getContent().size());
        verify(companyServiceClient, times(1)).getCompanyByIdOrStub(42L);
    }
}
