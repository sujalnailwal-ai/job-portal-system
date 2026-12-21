package com.example.payload;

import com.example.dto.response.JobResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiJobSearchResponse {
    private String query;
    private AiJobSearchFilters interpretedFilters;
    private List<AiJobMatch> results;
    private int totalFound;
    private boolean fallbackApplied;
    private boolean rankedByAi;

    @Builder.Default
    private LocalDateTime searchedAt = LocalDateTime.now();

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AiJobMatch {
        private JobResponse job;
        private Integer relevanceScore;
        private String matchReason;
    }
}
