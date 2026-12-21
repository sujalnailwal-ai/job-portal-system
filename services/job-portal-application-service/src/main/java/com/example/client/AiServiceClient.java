package com.example.client;

import com.example.domain.AiShortListStatus;
import com.example.dto.WorkExperienceResponse;
import com.example.dto.response.EducationResponse;
import com.example.dto.response.JobResponse;
import com.example.dto.response.JobSkillResponse;
import com.example.dto.response.ResumeResponse;
import com.example.dto.response.ResumeSkillResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
public class AiServiceClient {

    private final RestClient restClient;

    public AiServiceClient(
            RestClient.Builder loadBalancedRestClientBuilder,
            @Value("${services.ai-service.url:http://job-portal-ai-service}") String aiServiceUrl
    ) {
        this.restClient = loadBalancedRestClientBuilder
                .baseUrl(aiServiceUrl)
                .build();
    }

    public Optional<ScreeningResult> screenApplication(JobResponse job, ResumeResponse resume) {
        try {
            ScreeningPayload payload = ScreeningPayload.builder()
                    .jobTitle(job.getTitle())
                    .jobDescription(job.getDescription())
                    .experienceLevel(job.getExperienceLevel() != null ? job.getExperienceLevel().name() : null)
                    .requiredSkills(extractJobSkills(job))
                    .candidateSummary(resume.getSummary())
                    .candidateSkills(extractResumeSkills(resume))
                    .workExperience(mapWorkExperience(resume.getWorkExperience()))
                    .education(mapEducation(resume.getEducations()))
                    .build();

            ScreeningResult result = restClient.post()
                    .uri("/api/ai/application/screen")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(ScreeningResult.class);

            if (result == null || result.getShortListStatus() == null) {
                return Optional.empty();
            }
            return Optional.of(result);
        } catch (RestClientException e) {
            log.warn("AI screening failed for job {} and resume {}: {}", job.getId(), resume.getId(), e.getMessage());
            return Optional.empty();
        }
    }

    private List<String> extractJobSkills(JobResponse job) {
        if (job.getSkills() == null) {
            return Collections.emptyList();
        }
        return job.getSkills().stream()
                .map(JobSkillResponse::getName)
                .filter(name -> name != null && !name.isBlank())
                .toList();
    }

    private List<String> extractResumeSkills(ResumeResponse resume) {
        if (resume.getSkills() == null) {
            return Collections.emptyList();
        }
        return resume.getSkills().stream()
                .map(ResumeSkillResponse::getSkillName)
                .filter(name -> name != null && !name.isBlank())
                .toList();
    }

    private List<WorkExperienceItem> mapWorkExperience(List<WorkExperienceResponse> experiences) {
        if (experiences == null) {
            return Collections.emptyList();
        }
        return experiences.stream()
                .map(exp -> new WorkExperienceItem(exp.getJobTitle(), exp.getCompanyName(), exp.getDescription()))
                .toList();
    }

    private List<EducationItem> mapEducation(List<EducationResponse> educations) {
        if (educations == null) {
            return Collections.emptyList();
        }
        return educations.stream()
                .map(edu -> new EducationItem(edu.getDegree(), edu.getFieldOfStudy(), edu.getInstitutionName()))
                .toList();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScreeningPayload {
        private String jobTitle;
        private String jobDescription;
        private String experienceLevel;
        private List<String> requiredSkills;
        private String candidateSummary;
        private List<String> candidateSkills;
        private Integer yearsOfExperience;
        private List<WorkExperienceItem> workExperience;
        private List<EducationItem> education;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkExperienceItem {
        private String jobTitle;
        private String company;
        private String description;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EducationItem {
        private String degree;
        private String fieldOfStudy;
        private String institutionName;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScreeningResult {
        private Integer matchScore;
        private AiShortListStatus shortListStatus;
        private String summary;
    }
}
