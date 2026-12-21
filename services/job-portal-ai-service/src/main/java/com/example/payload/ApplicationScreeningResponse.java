package com.example.payload;

import com.example.domain.AiShortListStatus;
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
public class ApplicationScreeningResponse {
    private Integer matchScore;
    private AiShortListStatus shortListStatus;
    private String summary;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private List<String> strengths;
    private List<String> concerns;

    @Builder.Default
    private LocalDateTime screenedAt = LocalDateTime.now();
}
