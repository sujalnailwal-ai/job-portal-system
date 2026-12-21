package com.example.service;

import com.example.client.GeminiClient;
import com.example.client.JobServiceClient;
import com.example.domain.ExperienceLevel;
import com.example.domain.JobType;
import com.example.domain.WorkMode;
import com.example.dto.response.JobResponse;
import com.example.exception.AiServiceException;
import com.example.payload.AiJobSearchFilters;
import com.example.payload.AiJobSearchRequest;
import com.example.payload.AiJobSearchResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiSearchServiceTest {

    @Mock
    private GeminiClient geminiClient;

    @Mock
    private JobServiceClient jobServiceClient;

    @InjectMocks
    private AiSearchService aiSearchService;

    @Test
    void parseSearchQuery_normalizesValidEnumsAndDropsInvalidOnes() {
        AiSearchService.RawParsedFilters raw = new AiSearchService.RawParsedFilters();
        raw.setKeyword("Java Developer");
        raw.setLocation("Bengaluru");
        raw.setMinSalary(new BigDecimal("1500000"));
        raw.setMaxSalary(new BigDecimal("-10"));
        raw.setJobType("full-time");
        raw.setWorkMode("remote");
        raw.setExperienceLevel("UNKNOWN_LEVEL");
        raw.setSkills(List.of("Java", "Spring Boot"));
        raw.setExplanation("Remote full-time Java Developer roles in Bengaluru.");

        when(geminiClient.generateJsonObject(
                anyString(), anyString(), eq(AiSearchService.RawParsedFilters.class), anyDouble(), anyInt()))
                .thenReturn(raw);

        AiJobSearchFilters result = aiSearchService.parseSearchQuery("remote java dev in bengaluru");

        assertEquals("Java Developer", result.getKeyword());
        assertEquals("Bengaluru", result.getLocation());
        assertEquals(new BigDecimal("1500000"), result.getMinSalary());
        assertNull(result.getMaxSalary());
        assertEquals(JobType.FULL_TIME, result.getJobType());
        assertEquals(WorkMode.REMOTE, result.getWorkMode());
        assertNull(result.getExperienceLevel());
        assertEquals(List.of("Java", "Spring Boot"), result.getSkills());
    }

    @Test
    void searchJobs_ranksValidJobsIgnoresHallucinatedIdsAndClampsScores() {
        AiSearchService.RawParsedFilters rawFilters = new AiSearchService.RawParsedFilters();
        rawFilters.setKeyword("Java");
        rawFilters.setWorkMode("REMOTE");

        JobResponse job1 = JobResponse.builder().id(1L).title("Java Engineer").build();
        JobResponse job2 = JobResponse.builder().id(2L).title("Senior Java Architect").build();

        AiSearchService.RawJobRank rankHallucinated = new AiSearchService.RawJobRank();
        rankHallucinated.setJobId(999L);
        rankHallucinated.setRelevanceScore(99);
        rankHallucinated.setMatchReason("Fake job");

        AiSearchService.RawJobRank rank2 = new AiSearchService.RawJobRank();
        rank2.setJobId(2L);
        rank2.setRelevanceScore(120);
        rank2.setMatchReason("Strong senior match");

        AiSearchService.RawJobRank rank1 = new AiSearchService.RawJobRank();
        rank1.setJobId(1L);
        rank1.setRelevanceScore(75);
        rank1.setMatchReason("Good match");

        AiSearchService.RawRankingResponse rankingResponse = new AiSearchService.RawRankingResponse();
        rankingResponse.setMatches(List.of(rankHallucinated, rank1, rank2));

        when(geminiClient.generateJsonObject(
                anyString(), anyString(), eq(AiSearchService.RawParsedFilters.class), anyDouble(), anyInt()))
                .thenReturn(rawFilters);
        when(jobServiceClient.searchJobs(any())).thenReturn(List.of(job1, job2));
        when(geminiClient.generateJsonObject(
                anyString(), anyString(), eq(AiSearchService.RawRankingResponse.class), anyDouble(), anyInt()))
                .thenReturn(rankingResponse);

        AiJobSearchRequest request = new AiJobSearchRequest();
        request.setQuery("remote senior java");

        AiJobSearchResponse response = aiSearchService.searchJobs(request);

        assertEquals(2, response.getTotalFound());
        assertEquals(2, response.getResults().size());
        assertTrue(response.isRankedByAi());
        assertFalse(response.isFallbackApplied());
        assertEquals(2L, response.getResults().get(0).getJob().getId());
        assertEquals(100, response.getResults().get(0).getRelevanceScore());
        assertEquals(1L, response.getResults().get(1).getJob().getId());
        assertEquals(75, response.getResults().get(1).getRelevanceScore());
    }

    @Test
    void searchJobs_fallsBackToOpenJobsWhenStrictSearchIsEmpty() {
        AiSearchService.RawParsedFilters rawFilters = new AiSearchService.RawParsedFilters();
        rawFilters.setKeyword("Rust");
        rawFilters.setExperienceLevel("LEAD");

        JobResponse openJob = JobResponse.builder().id(10L).title("Backend Engineer").build();

        when(geminiClient.generateJsonObject(
                anyString(), anyString(), eq(AiSearchService.RawParsedFilters.class), anyDouble(), anyInt()))
                .thenReturn(rawFilters);
        when(jobServiceClient.searchJobs(any())).thenReturn(List.of());
        when(jobServiceClient.getOpenJobs()).thenReturn(List.of(openJob));

        AiJobSearchRequest request = new AiJobSearchRequest();
        request.setQuery("lead rust engineer");
        request.setIncludeRanking(false);

        AiJobSearchResponse response = aiSearchService.searchJobs(request);

        assertTrue(response.isFallbackApplied());
        assertFalse(response.isRankedByAi());
        assertEquals(1, response.getResults().size());
        assertEquals(10L, response.getResults().get(0).getJob().getId());
        assertEquals(ExperienceLevel.LEAD, response.getInterpretedFilters().getExperienceLevel());
        verify(geminiClient, never()).generateJsonObject(
                anyString(), anyString(), eq(AiSearchService.RawRankingResponse.class), anyDouble(), anyInt());
    }

    @Test
    void searchJobs_returnsUnrankedResultsWhenAiRankingFails() {
        AiSearchService.RawParsedFilters rawFilters = new AiSearchService.RawParsedFilters();
        rawFilters.setKeyword("Spring");

        JobResponse job = JobResponse.builder().id(5L).title("Spring Boot Developer").build();

        when(geminiClient.generateJsonObject(
                anyString(), anyString(), eq(AiSearchService.RawParsedFilters.class), anyDouble(), anyInt()))
                .thenReturn(rawFilters);
        when(jobServiceClient.searchJobs(any())).thenReturn(List.of(job));
        when(geminiClient.generateJsonObject(
                anyString(), anyString(), eq(AiSearchService.RawRankingResponse.class), anyDouble(), anyInt()))
                .thenThrow(new AiServiceException("Gemini timeout"));

        AiJobSearchRequest request = new AiJobSearchRequest();
        request.setQuery("spring boot jobs");

        AiJobSearchResponse response = aiSearchService.searchJobs(request);

        assertFalse(response.isRankedByAi());
        assertEquals(1, response.getResults().size());
        assertEquals(5L, response.getResults().get(0).getJob().getId());
    }
}
