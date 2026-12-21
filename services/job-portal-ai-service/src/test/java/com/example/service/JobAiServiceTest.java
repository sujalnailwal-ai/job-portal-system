package com.example.service;

import com.example.client.GeminiClient;
import com.example.client.JobServiceClient;
import com.example.payload.AiTextResponse;
import com.example.payload.InterviewQuestionsRequest;
import com.example.payload.InterviewQuestionsResponse;
import com.example.payload.JobDescriptionRequest;
import com.example.payload.JobSkillsSuggestionRequest;
import com.example.payload.JobSkillsSuggestionResponse;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobAiServiceTest {

    @Mock
    private GeminiClient geminiClient;
    @Mock
    private JobServiceClient jobServiceClient;

    @InjectMocks
    private JobAiService jobAiService;

    @Test
    void generateJobDescription_formatsAllFieldsInCorrectPositions() {
        JobDescriptionRequest req = new JobDescriptionRequest();
        req.setTitle("Senior Java Developer");
        req.setCompanyName("Acme Corp");
        req.setLocation("Bengaluru");
        req.setJobType("FULL_TIME");
        req.setWorkMode("HYBRID");
        req.setExperienceLevel("SENIOR");
        req.setSalaryRange("25-35 LPA");
        req.setSkills(List.of("Java 21", "Spring Boot"));
        req.setResponsibilities("Build microservices");
        req.setRequirements("5+ years experience");
        req.setBenefits("Health insurance");

        when(geminiClient.generateText(anyString(), anyString())).thenReturn("Generated JD");

        AiTextResponse response = jobAiService.generateJobDescription(req);

        assertEquals("Generated JD", response.getContent());
        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        verify(geminiClient).generateText(anyString(), promptCaptor.capture());

        String prompt = promptCaptor.getValue();
        assertTrue(prompt.contains("Job title: Senior Java Developer"));
        assertTrue(prompt.contains("Company: Acme Corp"));
        assertTrue(prompt.contains("Location: Bengaluru"));
        assertTrue(prompt.contains("Job type: FULL_TIME"));
        assertTrue(prompt.contains("Work mode: HYBRID"));
        assertTrue(prompt.contains("Experience level: SENIOR"));
        assertTrue(prompt.contains("Salary range: 25-35 LPA"));
        assertTrue(prompt.contains("Required skills: Java 21, Spring Boot"));
        assertTrue(prompt.contains("Responsibilities: Build microservices"));
        assertTrue(prompt.contains("Requirements: 5+ years experience"));
        assertTrue(prompt.contains("Benefits: Health insurance"));
    }

    @Test
    void suggestSkills_handlesNullListsGracefully() {
        JobSkillsSuggestionRequest req = new JobSkillsSuggestionRequest();
        req.setTitle("Backend Engineer");

        when(geminiClient.generateJsonObject(
                anyString(), anyString(), eq(JobSkillsSuggestionResponse.class), anyDouble(), anyInt()))
                .thenReturn(new JobSkillsSuggestionResponse(null, List.of("Docker"), null));

        JobSkillsSuggestionResponse result = jobAiService.suggestSkills(req);

        assertTrue(result.getRequiredSkills().isEmpty());
        assertEquals(List.of("Docker"), result.getNiceToHaveSkills());
    }

    @Test
    void generateInterviewQuestions_defaultsQuestionCountToSix() {
        InterviewQuestionsRequest req = new InterviewQuestionsRequest();
        req.setTitle("Java Developer");

        InterviewQuestionsResponse.InterviewQuestion q = InterviewQuestionsResponse.InterviewQuestion.builder()
                .category("Technical")
                .question("Explain virtual threads in Java 21.")
                .whatToLookFor("Concurrency trade-offs and pinning.")
                .build();

        when(geminiClient.generateJsonObject(
                anyString(), anyString(), eq(InterviewQuestionsResponse.class), anyDouble(), anyInt()))
                .thenReturn(InterviewQuestionsResponse.builder().questions(List.of(q)).build());

        InterviewQuestionsResponse result = jobAiService.generateInterviewQuestions(req);

        assertEquals(1, result.getQuestions().size());
        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        verify(geminiClient).generateJsonObject(
                anyString(), promptCaptor.capture(), eq(InterviewQuestionsResponse.class), anyDouble(), anyInt());
        assertTrue(promptCaptor.getValue().contains("Generate 6 targeted interview questions"));
    }
}
