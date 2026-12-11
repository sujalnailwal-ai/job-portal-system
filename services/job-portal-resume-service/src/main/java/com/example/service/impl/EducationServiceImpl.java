package com.example.service.impl;

import com.example.dto.response.EducationResponse;
import com.example.model.Education;
import com.example.model.Resume;
import com.example.payload.AddEducationRequest;
import com.example.repository.EducationRepository;
import com.example.repository.ResumeRepository;
import com.example.service.EducationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EducationServiceImpl implements EducationService {

    private final EducationRepository educationRepository;
    private final ResumeRepository resumeRepository;

    @Override
    public EducationResponse addEducation(Long resumeId, Long candidateId, AddEducationRequest req) throws Exception {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new Exception("Resume not found"));

        if (!resume.getCandidateId().equals(candidateId)) {
            throw new Exception("Resume not found by id");
        }

        Education education = Education.builder()
                .resume(resume)
                .institutionName(req.getInstitutionName())
                .degree(req.getDegree())
                .fieldOfStudy(req.getFieldOfStudy())
                .grade(req.getGrade())
                .startDate(req.getStartDate())
                .endDate(req.getEndDate())
                .isCurrentlyStudying(req.getIsCurrentlyStudying() != null ? req.getIsCurrentlyStudying() : false)
                .description(req.getDescription())
                .displayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : 0)
                .build();

        Education saved = educationRepository.save(education);
        return mapToResponse(saved);
    }

    @Override
    public List<EducationResponse> getEducations(Long resumeId) {
        return educationRepository.findByResumeIdOrderByDisplayOrderAsc(resumeId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public EducationResponse updateEducation(Long educationId, Long resumeId, Long candidateId, AddEducationRequest req) throws Exception {
        Education education = educationRepository.findById(educationId)
                .orElseThrow(() -> new Exception("Education not found"));

        if (!education.getResume().getId().equals(resumeId)) {
            throw new Exception("Education not found for this resume");
        }
        if (!education.getResume().getCandidateId().equals(candidateId)) {
            throw new Exception("Resume not found by id");
        }

        education.setInstitutionName(req.getInstitutionName());
        education.setDegree(req.getDegree());
        education.setFieldOfStudy(req.getFieldOfStudy());
        education.setGrade(req.getGrade());
        education.setStartDate(req.getStartDate());
        education.setEndDate(req.getEndDate());
        education.setIsCurrentlyStudying(req.getIsCurrentlyStudying() != null ? req.getIsCurrentlyStudying() : education.getIsCurrentlyStudying());
        education.setDescription(req.getDescription());
        education.setDisplayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : education.getDisplayOrder());

        Education updated = educationRepository.save(education);
        return mapToResponse(updated);
    }

    @Override
    public void deleteEducation(Long educationId, Long resumeId, Long candidateId) throws Exception {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new Exception("Resume not found"));

        if (!resume.getCandidateId().equals(candidateId)) {
            throw new Exception("Resume not found by id");
        }

        Education education = educationRepository.findById(educationId)
                .orElseThrow(() -> new Exception("Education not found"));

        if (!education.getResume().getId().equals(resumeId)) {
            throw new Exception("Education not found for this resume");
        }

        educationRepository.delete(education);
    }

    private EducationResponse mapToResponse(Education education) {
        return EducationResponse.builder()
                .id(education.getId())
                .institutionName(education.getInstitutionName())
                .degree(education.getDegree())
                .fieldOfStudy(education.getFieldOfStudy())
                .grade(education.getGrade())
                .startDate(education.getStartDate())
                .endDate(education.getEndDate())
                .isCurrentlyStudying(education.getIsCurrentlyStudying())
                .description(education.getDescription())
                .displayOrder(education.getDisplayOrder())
                .build();
    }
}
