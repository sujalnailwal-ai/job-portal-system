package com.example.service.impl;

import com.example.client.CompanyServiceClient;
import com.example.domain.JobStatus;
import com.example.dto.request.JobRequest;
import com.example.dto.response.CompanyResponse;
import com.example.dto.response.JobResponse;
import com.example.mapper.JobMapper;
import com.example.model.Job;
import com.example.model.JobCategory;
import com.example.model.JobSkill;
import com.example.model.JobTag;
import com.example.model.embeddable.JobLocation;
import com.example.model.embeddable.SalaryRange;
import com.example.payload.JobSearchRequest;
import com.example.repository.JobRepository;
import com.example.repository.JobSpecification;
import com.example.service.JobCategoryService;
import com.example.service.JobService;
import com.example.service.JobSkillService;
import com.example.service.JobTagService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final JobCategoryService jobCategoryService;
    private final JobSkillService jobSkillService;
    private final JobTagService jobTagService;
    private final CompanyServiceClient companyServiceClient;

    @Override
    public JobResponse createJob(Long employerId, JobRequest req) throws Exception {

        JobCategory category =jobCategoryService.getCategoryEntityById(req.getCategoryId());

        Set<JobSkill> skills =req.getSkillIds()!=null?
                jobSkillService.getSkillsByIds(req.getSkillIds()):
                Collections.emptySet();

        Set<JobTag> tags = req.getTagIds()!=null?
                jobTagService.getTagsByIds(req.getTagIds()):
                Collections.emptySet();


        Long companyId = companyServiceClient.getMyCompany(employerId).getId();
        Job job = Job.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .requirements(req.getRequirements())
                .responsibilities(req.getResponsibilities())
                .benefits(req.getBenefits())
                .companyId(companyId)
                .employerId(employerId)
                .skills(skills)
                .jobCategory(category)
                .tags(tags)
                .location(buildLocation(req))
                .salaryRange(buildSalaryrange(req))
                .jobType(req.getJobType())
                .workMode(req.getWorkMode())
                .jobStatus(JobStatus.DRAFT)
                .experienceLevel(req.getExperienceLevel())
                .openings(req.getOpenings()!=null ? req.getOpenings() : 1)
                .applicationDeadLine(req.getApplicationDeadline())
                .expiresAt(req.getExpiresAt())
                .build();
        Job savedJob=jobRepository.save(job);
        return convertToResponse(savedJob);
    }


    @Override
    public JobResponse getJobById(Long id) throws Exception {
        Job job = jobRepository.findById(id)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
        return convertToResponse(job);
    }

    @Override
    public Page<JobResponse> getJobs(JobSearchRequest request, Pageable pageable) {
        Page<Job> jobPage = jobRepository.findAll(JobSpecification.build(request), pageable);
        return convertPageToResponse(jobPage);
    }

    @Override
    public Page<JobResponse> getJobsByCompany(Long companyId, Pageable pageable) {
        Page<Job> jobPage = jobRepository.findByCompanyId(companyId, pageable);
        if (jobPage.isEmpty()) {
            return Page.empty(pageable);
        }
        CompanyResponse company = companyServiceClient.getCompanyByIdOrStub(companyId);
        List<JobResponse> content = jobPage.getContent().stream()
                .map(job -> JobMapper.toResponse(job, company))
                .toList();
        return new PageImpl<>(content, pageable, jobPage.getTotalElements());
    }

    @Override
    public JobResponse updateJob(Long jobId, Long employerId, JobRequest req) throws Exception {
        Job job = jobRepository.findById(jobId).orElseThrow(()->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
        assertEmployer(job,employerId);
        JobCategory category =jobCategoryService.getCategoryEntityById(req.getCategoryId());
        Set<JobSkill> skills =req.getSkillIds()!=null?
                jobSkillService.getSkillsByIds(req.getSkillIds()):
                Collections.emptySet();

        Set<JobTag> tags = req.getTagIds()!=null?
                jobTagService.getTagsByIds(req.getTagIds()):
                Collections.emptySet();

        job.setTitle(req.getTitle());
        job.setDescription(req.getDescription());
        job.setRequirements(req.getRequirements());
        job.setResponsibilities(req.getResponsibilities());
        job.setBenefits(req.getBenefits());
        job.setJobCategory(category);
        job.setSkills(skills);
        job.setTags(tags);
        job.setLocation(buildLocation(req));
        job.setSalaryRange(buildSalaryrange(req));
        job.setJobType(req.getJobType());
        job.setWorkMode(req.getWorkMode());
        job.setExperienceLevel(req.getExperienceLevel());
        job.setOpenings(req.getOpenings() != null ? req.getOpenings() : job.getOpenings());
        job.setApplicationDeadLine(req.getApplicationDeadline());
        job.setExpiresAt(req.getExpiresAt());

        return convertToResponse(jobRepository.save(job));

    }

    @Override
    public JobResponse publishJob(Long jobId, Long employerId) throws Exception {
        Job job = jobRepository.findById(jobId).orElseThrow(()->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
        assertEmployer(job,employerId);
        if (job.getJobStatus()==JobStatus.CLOSED||job.getJobStatus()==JobStatus.EXPIRED){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Job is closed or expired");
        }
        job.setJobStatus(JobStatus.OPEN);
        job.setPublishedAt(LocalDateTime.now());
        job.setActive(true);
        return convertToResponse(jobRepository.save(job));
    }

    @Override
    public JobResponse closeJob(Long jobId, Long employerId) throws Exception {
        Job job = jobRepository.findById(jobId).orElseThrow(()->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
        assertEmployer(job,employerId);

        job.setJobStatus(JobStatus.CLOSED);
        job.setClosedAt(LocalDateTime.now());
        job.setActive(false);
        return convertToResponse(jobRepository.save(job));
    }

    @Override
    public void deleteJob(Long jobId, Long employerId) throws Exception {
        Job job = jobRepository.findById(jobId).orElseThrow(()->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
        assertEmployer(job,employerId);
        jobRepository.delete(job);

    }

    @Override
    public Page<JobResponse> getAllJobsAdmin(Pageable pageable) {
        return convertPageToResponse(jobRepository.findAll(pageable));
    }

    private Page<JobResponse> convertPageToResponse(Page<Job> jobPage) {
        List<JobResponse> content = convertListToResponse(jobPage.getContent());
        return new PageImpl<>(content, jobPage.getPageable(), jobPage.getTotalElements());
    }

    private List<JobResponse> convertListToResponse(List<Job> jobs) {
        Map<Long, CompanyResponse> companyCache = new HashMap<>();
        return jobs.stream()
                .map(job -> {
                    CompanyResponse company = companyCache.computeIfAbsent(
                            job.getCompanyId(),
                            companyServiceClient::getCompanyByIdOrStub
                    );
                    return JobMapper.toResponse(job, company);
                })
                .toList();
    }






    private JobResponse convertToResponse(Job savedJob) {
        CompanyResponse res = companyServiceClient.getCompanyByIdOrStub(savedJob.getCompanyId());
        return JobMapper.toResponse(savedJob, res);
    }

    private SalaryRange buildSalaryrange(JobRequest req) {
        return SalaryRange.builder()
                .minSalary(req.getMinSalary())
                .maxSalary(req.getMaxSalary())
                .build();
    }

    private JobLocation buildLocation(JobRequest req) {
        return JobLocation.builder()
                .address(req.getAddress())
                .city(req.getCity())
                .state(req.getState())
                .country(req.getCountry())
                .zipCode(req.getZipCode())
                .build();
    }

    private void assertEmployer(Job job, Long employerId) throws Exception {
        if (!job.getEmployerId().equals(employerId)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not the owner");
        }
    }
}
