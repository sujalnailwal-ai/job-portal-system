package com.example.service.impl;

import com.example.dto.WorkExperienceResponse;
import com.example.model.Resume;
import com.example.model.WorkExperience;
import com.example.payload.AddWorkExperience;
import com.example.repository.ResumeRepository;
import com.example.repository.WorkExperienceRepository;
import com.example.service.WorkExperienceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;



@Service
@RequiredArgsConstructor
public class WorkExperienceServiceImpl implements WorkExperienceService {

    private final WorkExperienceRepository repository;
    private final ResumeRepository resumeRepository;

    @Override
    public WorkExperienceResponse addWorkExperience(Long resumeId, Long candidateId, AddWorkExperience req) throws Exception {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new Exception("Resume not found"));



        if (!resume.getCandidateId().equals(candidateId)) {
            throw new Exception("Resume not found by id");
        }

        WorkExperience workExperience = WorkExperience.builder()
                .resume(resume)
                .companyName(req.getCompanyName())
                .companyLogoUrl(req.getCompanyLogoUrl())
                .jobTitle(req.getJobTitle())
                .employmentTime(req.getEmploymentTime())
                .location(req.getLocation())
                .description(req.getDescription())
                .startedDate(req.getStartedDate())
                .endDate(req.getEndDate())
                .isCurrentJob(req.getIsCurrentJob() != null ? req.getIsCurrentJob() : false)
                .technologies(req.getTechnologies() != null ? req.getTechnologies() : List.of())
                .displayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : 0)
                .build();

        WorkExperience saved = repository.save(workExperience);
        return mapToResponse(saved);
    }

    @Override
    public List<WorkExperienceResponse> getWorkExperiences(Long resumeId) {
        return repository.findByResumeId(resumeId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public WorkExperienceResponse updateWorkExperience(Long resumeId, Long workExperienceId,Long candidateId, AddWorkExperience req) throws Exception {
        WorkExperience workExperience = repository.findById(workExperienceId)
                .orElseThrow(() -> new Exception("Work experience not found"));

        if (!workExperience.getResume().getId().equals(resumeId)) {
            throw new Exception("Work experience not found for this resume");
        }
        if (!workExperience.getResume().getCandidateId().equals(candidateId)) {
            throw new Exception("Resume not found by id");
        }

        workExperience.setCompanyName(req.getCompanyName());
        workExperience.setCompanyLogoUrl(req.getCompanyLogoUrl());
        workExperience.setJobTitle(req.getJobTitle());
        workExperience.setEmploymentTime(req.getEmploymentTime());
        workExperience.setLocation(req.getLocation());
        workExperience.setDescription(req.getDescription());
        workExperience.setStartedDate(req.getStartedDate());
        workExperience.setEndDate(req.getEndDate());
        workExperience.setIsCurrentJob(req.getIsCurrentJob() != null ? req.getIsCurrentJob() : false);
        workExperience.setTechnologies(req.getTechnologies() != null ? req.getTechnologies() : List.of());
        workExperience.setDisplayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : 0);

        WorkExperience updated = repository.save(workExperience);
        return mapToResponse(updated);
    }

    @Override
    public void deleteWorkExperience(Long resumeId, Long workExperienceId, Long candidateId) throws Exception {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new Exception("Resume not found"));

        if (!resume.getCandidateId().equals(candidateId)) {
            throw new Exception("Resume not found by id");
        }

        WorkExperience workExperience = repository.findById(workExperienceId)
                .orElseThrow(() -> new Exception("Work experience not found"));

        if (!workExperience.getResume().getId().equals(resumeId)) {
            throw new Exception("Work experience not found for this resume");
        }

        repository.delete(workExperience);
    }

    private WorkExperienceResponse mapToResponse(WorkExperience workExperience) {
        return WorkExperienceResponse.builder()
                .id(workExperience.getId())
                .companyName(workExperience.getCompanyName())
                .companyLogoUrl(workExperience.getCompanyLogoUrl())
                .jobTitle(workExperience.getJobTitle())
                .employmentTime(workExperience.getEmploymentTime())
                .location(workExperience.getLocation())
                .description(workExperience.getDescription())
                .startedDate(workExperience.getStartedDate())
                .endDate(workExperience.getEndDate())
                .isCurrentJob(workExperience.getIsCurrentJob())
                .technologies(workExperience.getTechnologies())
                .displayOrder(workExperience.getDisplayOrder())
                .build();
    }
}
