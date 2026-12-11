package com.example.dto.response;

import com.example.domain.ResumeTemplate;
import com.example.domain.ResumeVisibility;
import com.example.dto.PersonalInfoResponse;
import com.example.dto.WorkExperienceResponse;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeResponse {

    private Long id;
    private Long candidateId;
    private String title;
    private ResumeTemplate template;
    private ResumeVisibility visibility;
    private Boolean isDefault;
    private PersonalInfoResponse personalInfo;
    private String summary;
    private Integer completionScore;
    private LocalDateTime createdAt;
    private LocalDateTime updateAt;

    private List<WorkExperienceResponse> workExperience;
    private List<EducationResponse> educations;
    private List<ResumeSkillResponse> skills;
    private List<ProjectResponse> projects;
    private List<LanguageResponse> languages;
    private List<CertificateResponse> certificates;
    private List<AwardResponse> awards;



}
