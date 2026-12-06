package com.example.service.impl;

import com.example.dto.request.JobRequest;
import com.example.dto.response.CompanyResponse;
import com.example.dto.response.JobResponse;
import com.example.mapper.JobMapper;
import com.example.model.Job;
import com.example.model.embeddable.JobLocation;
import com.example.model.embeddable.SalaryRange;
import com.example.payload.JobSearchRequest;
import com.example.repository.JobRepository;
import com.example.repository.JobSpecification;
import com.example.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;

    @Override
    public JobResponse createJob(Long employerId, JobRequest req) {
        Long companyId=1L;
        Job job = Job.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .requirements(req.getRequirements())
                .responsibilities(req.getResponsibilities())
                .benefits(req.getBenefits())
                .companyId(companyId)
                .location(buildLocation(req))
                .salaryRange(buildSalaryrange(req))
                .jobType(req.getJobType())
                .workMode(req.getWorkMode())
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
        Job job = jobRepository.findById(id).orElseThrow(()-> new Exception("Job not found"));
        return convertToResponse(job);
    }

    @Override
    public List<JobResponse> getJobs(JobSearchRequest request) {
        List<Job> jobs = jobRepository.findAll(JobSpecification.build(request));
        return jobs.stream().map(
                this::convertToResponse
        ).toList();
    }

    @Override
    public List<JobResponse> getJobsByCompany(Long companyId) {
        List<Job> jobs = jobRepository.findByCompanyId(companyId);
        return jobs.stream().map(
                this::convertToResponse
        ).toList();
    }

    @Override
    public JobResponse updateJob(Long jobId, Long employerId, JobRequest req) {
        return null;
    }

    @Override
    public JobResponse publishJob(Long jobId, Long employerId) {
        return null;
    }

    @Override
    public JobResponse closeJob(Long jobId, Long employerId) {
        return null;
    }

    @Override
    public JobResponse deleteJob(Long jobId, Long employerId) {
        return null;
    }

    @Override
    public List<JobResponse> getAllJobsAdmin() {
        return List.of();
    }






    private JobResponse convertToResponse(Job savedJob) {
        CompanyResponse res = CompanyResponse.builder().id(savedJob.getCompanyId()).build();
        return JobMapper.toResponse(savedJob,res);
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
}
