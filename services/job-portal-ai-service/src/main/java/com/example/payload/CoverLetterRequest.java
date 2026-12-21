package com.example.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class CoverLetterRequest {

    @NotBlank(message = "Target job title is required")
    private String jobTitle;

    private String companyName;
    private String jobDescription;
    private String candidateName;
    private String resumeSummary;
    private List<String> skills;
    private List<ResumeSummaryRequest.WorkExperienceInfo> workExperience;
    private String tone;
}
