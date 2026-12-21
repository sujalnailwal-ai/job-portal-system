package com.example.service;

import com.example.client.GeminiClient;
import com.example.client.JobServiceClient;
import com.example.client.ResumeServiceClient;
import com.example.domain.AiShortListStatus;
import com.example.payload.ApplicationScreeningRequest;
import com.example.payload.ApplicationScreeningResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationAiServiceTest {

    @Mock
    private GeminiClient geminiClient;
    @Mock
    private JobServiceClient jobServiceClient;
    @Mock
    private ResumeServiceClient resumeServiceClient;

    @InjectMocks
    private ApplicationAiService applicationAiService;

    @Test
    void screenApplication_clampsScoreAndMapsShortListStatus() {
        ApplicationScreeningRequest req = new ApplicationScreeningRequest();
        req.setJobTitle("Java Backend Developer");
        req.setRequiredSkills(List.of("Java", "Spring Boot"));
        req.setCandidateSkills(List.of("Java", "Spring Boot", "Docker"));

        ApplicationScreeningResponse raw = ApplicationScreeningResponse.builder()
                .matchScore(120)
                .summary("Strong fit.")
                .matchedSkills(List.of("Java", "Spring Boot"))
                .build();

        when(geminiClient.generateJsonObject(
                anyString(), anyString(), eq(ApplicationScreeningResponse.class), anyDouble(), anyInt()))
                .thenReturn(raw);

        ApplicationScreeningResponse result = applicationAiService.screenApplication(req);

        assertEquals(100, result.getMatchScore());
        assertEquals(AiShortListStatus.AUTO_SHORTLISTED, result.getShortListStatus());
        assertEquals("Strong fit.", result.getSummary());
        assertTrue(result.getMissingSkills().isEmpty());
    }

    @Test
    void mapShortListStatus_coversAllThresholds() {
        assertEquals(AiShortListStatus.AUTO_SHORTLISTED, applicationAiService.mapShortListStatus(80));
        assertEquals(AiShortListStatus.AUTO_SHORTLISTED, applicationAiService.mapShortListStatus(95));
        assertEquals(AiShortListStatus.REVIEW_RECOMMENDED, applicationAiService.mapShortListStatus(79));
        assertEquals(AiShortListStatus.REVIEW_RECOMMENDED, applicationAiService.mapShortListStatus(60));
        assertEquals(AiShortListStatus.PENDING_REVIEW, applicationAiService.mapShortListStatus(59));
        assertEquals(AiShortListStatus.PENDING_REVIEW, applicationAiService.mapShortListStatus(40));
        assertEquals(AiShortListStatus.LOW_MATCH, applicationAiService.mapShortListStatus(39));
        assertEquals(AiShortListStatus.LOW_MATCH, applicationAiService.mapShortListStatus(0));
    }
}
