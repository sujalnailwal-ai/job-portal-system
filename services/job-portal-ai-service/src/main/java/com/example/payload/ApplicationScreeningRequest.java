package com.example.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class ApplicationScreeningRequest {

    @NotBlank(message = "Job title is required")
    private String jobTitle;

    private String jobDescription;
    private String experienceLevel;
    private List<String> requiredSkills;

    private String candidateSummary;
    private List<String> candidateSkills;
    private Integer yearsOfExperience;
    private List<ResumeSummaryRequest.WorkExperienceInfo> workExperience;
    private List<ResumeSummaryRequest.EducationInfo> education;
}
