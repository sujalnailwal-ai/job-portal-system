package com.example.service;

import com.example.client.GeminiClient;
import com.example.client.JobServiceClient;
import com.example.client.ResumeServiceClient;
import com.example.dto.PersonalInfoResponse;
import com.example.dto.WorkExperienceResponse;
import com.example.dto.response.CompanyResponse;
import com.example.dto.response.JobResponse;
import com.example.dto.response.ResumeResponse;
import com.example.dto.response.ResumeSkillResponse;
import com.example.payload.AiTextResponse;
import com.example.payload.CoverLetterRequest;
import com.example.payload.ResumeImprovementRequest;
import com.example.payload.ResumeSummaryRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiResumeServiceTest {

    @Mock
    private GeminiClient geminiClient;
    @Mock
    private ResumeServiceClient resumeServiceClient;
    @Mock
    private JobServiceClient jobServiceClient;

    @InjectMocks
    private AiResumeService aiResumeService;

    @Test
    void generateProfessionalSummary_handlesNullNestedFields() {
        ResumeSummaryRequest.WorkExperienceInfo exp = new ResumeSummaryRequest.WorkExperienceInfo();
        exp.setJobTitle("Software Engineer");

        ResumeSummaryRequest req = new ResumeSummaryRequest();
        req.setTargetJobTitle("Backend Engineer");
        req.setWorkExperience(List.of(exp));

        when(geminiClient.generateText(anyString(), anyString())).thenReturn("Experienced backend engineer.");

        AiTextResponse response = aiResumeService.generateProfessionalSummary(req);

        assertEquals("Experienced backend engineer.", response.getContent());
        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        verify(geminiClient).generateText(anyString(), promptCaptor.capture());
        assertTrue(promptCaptor.getValue().contains("- Software Engineer at Not specified: Not specified"));
    }

    @Test
    void generateCoverLetter_includesJobAndCandidateDetails() {
        CoverLetterRequest req = new CoverLetterRequest();
        req.setJobTitle("Java Developer");
        req.setCompanyName("Acme Corp");
        req.setCandidateName("Sujal");
        req.setSkills(List.of("Java", "Spring Cloud"));

        when(geminiClient.generateText(anyString(), anyString())).thenReturn("Dear Hiring Manager...");

        AiTextResponse response = aiResumeService.generateCoverLetter(req);

        assertEquals("Dear Hiring Manager...", response.getContent());
        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        verify(geminiClient).generateText(anyString(), promptCaptor.capture());
        assertTrue(promptCaptor.getValue().contains("Job title: Java Developer"));
        assertTrue(promptCaptor.getValue().contains("Company: Acme Corp"));
        assertTrue(promptCaptor.getValue().contains("Candidate name: Sujal"));
        assertTrue(promptCaptor.getValue().contains("Skills: Java, Spring Cloud"));
    }

    @Test
    void improveResumeContent_usesLowerTemperature() {
        ResumeImprovementRequest req = new ResumeImprovementRequest();
        req.setContent("Worked on backend APIs");
        req.setSection("Experience");
        req.setTargetJobTitle("Senior Java Developer");

        when(geminiClient.generateText(anyString(), anyString(), anyDouble(), anyInt()))
                .thenReturn("Designed and maintained scalable REST APIs.");

        AiTextResponse response = aiResumeService.improveResumeContent(req);

        assertEquals("Designed and maintained scalable REST APIs.", response.getContent());
        verify(geminiClient).generateText(anyString(), anyString(), anyDouble(), anyInt());
    }

    @Test
    void generateCoverLetterByIds_fetchesResumeAndJobAndBuildsPrompt() {
        ResumeResponse resume = ResumeResponse.builder()
                .id(12L)
                .personalInfo(PersonalInfoResponse.builder().firstName("Sujal").lastName("Nailwal").build())
                .skills(List.of(ResumeSkillResponse.builder().skillName("Java 21").build()))
                .workExperience(List.of(WorkExperienceResponse.builder()
                        .jobTitle("Backend Dev").companyName("OldCorp").description("Built APIs").build()))
                .build();
        JobResponse job = JobResponse.builder()
                .id(55L)
                .title("Senior Java Engineer")
                .company(CompanyResponse.builder().id(9L).name("NewCorp").build())
                .description("Spring Boot microservices")
                .build();

        when(resumeServiceClient.getResumeById(12L, 7L)).thenReturn(resume);
        when(jobServiceClient.getJobById(55L)).thenReturn(job);
        when(geminiClient.generateText(anyString(), anyString())).thenReturn("Tailored cover letter");

        AiTextResponse response = aiResumeService.generateCoverLetterByIds(12L, 55L, 7L, "confident");

        assertEquals("Tailored cover letter", response.getContent());
        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        verify(geminiClient).generateText(anyString(), promptCaptor.capture());
        assertTrue(promptCaptor.getValue().contains("Job title: Senior Java Engineer"));
        assertTrue(promptCaptor.getValue().contains("Company: NewCorp"));
        assertTrue(promptCaptor.getValue().contains("Candidate name: Sujal Nailwal"));
    }
}
