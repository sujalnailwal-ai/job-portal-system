package com.example.mapper;

import com.example.dto.response.CompanyResponse;
import com.example.dto.response.JobResponse;
import com.example.dto.response.JobSkillResponse;
import com.example.dto.response.JobTagResponse;
import com.example.model.Job;
import com.example.model.embeddable.JobLocation;
import com.example.model.embeddable.SalaryRange;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

public class JobMapper {
    public static JobResponse toResponse(Job job, CompanyResponse companyResponse){

        JobLocation loc = job.getLocation() != null ? job.getLocation() : new JobLocation();
        SalaryRange sal=job.getSalaryRange() != null ? job.getSalaryRange() : new SalaryRange();

        Set<JobSkillResponse> skills = job.getSkills()==null?
                Collections.emptySet() :
                job.getSkills().stream()
                        .map(JobSkillMapper::toSkillResponse)
                        .collect(Collectors.toSet());

        Set<JobTagResponse> tags = job.getTags()==null?
                Collections.emptySet():
                job.getTags().stream().map(JobTagMapper::toTagResponse)
                        .collect(Collectors.toSet());



        return JobResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .requirements(job.getRequirements())
                .responsibilities(job.getResponsibilities())
                .benefits(job.getBenefits())
                .category(JobCategoryMapper.toCategoryResponse(job.getJobCategory(),false))
                .skills(skills)
                .tags(tags)
                .company(companyResponse)
                .employerId(job.getEmployerId())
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
