package com.example.payload;

import com.example.domain.AiShortListStatus;
import com.example.domain.ApplicationStatus;
import lombok.Data;


@Data
public class CompanyApplicationFilterRequest {
    private Long jobId;
    private ApplicationStatus status;
    private Boolean isStarred;
    private AiShortListStatus shortListStatus;
    private Integer minAiScore;
    private String sortBy;
}
