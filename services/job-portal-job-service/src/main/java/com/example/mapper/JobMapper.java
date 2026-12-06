package com.example.mapper;

import com.example.dto.response.CompanyResponse;
import com.example.dto.response.JobResponse;
import com.example.model.Job;
import com.example.model.embeddable.JobLocation;
import com.example.model.embeddable.SalaryRange;

public class JobMapper {
    public static JobResponse toResponse(Job job, CompanyResponse companyResponse){

        JobLocation loc = job.getLocation();
        SalaryRange sal=job.getSalaryRange();
        return JobResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .requirements(job.getRequirements())
                .responsibilities(job.getResponsibilities())
                .benefits(job.getBenefits())
                .company(companyResponse)
                .address(loc.getAddress())
                .city(loc.getCity())
                .country(loc.getCountry())
                .state(loc.getState())
                .zipCode(loc.getZipCode())
                .minSalary(sal.getMinSalary())
                .maxSalary(sal.getMaxSalary())
                .jobType(job.getJobType())
                .workMode(job.getWorkMode())
                .experienceLevel(job.getExperienceLevel())
                .jobStatus(job.getJobStatus())
                .openings(job.getOpenings())
                .applicationDeadline(job.getApplicationDeadLine())
                .expiresAt(job.getExpiresAt())
                .active(job.getActive())
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .publishedAt(job.getPublishedAt())
                .closedAt(job.getClosedAt())
                .build();

    }
}
