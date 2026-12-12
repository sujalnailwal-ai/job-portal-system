package com.example.dto.response;

import com.example.domain.AiShortListStatus;
import com.example.domain.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationResponse {
    private Long id;
    private Long candidateId;
    private Long jobId;
    private Long companyId;
    private Long employerId;
    private Long resumeId;
    private ApplicationStatus status;
    private String coverLetter;
    private BigDecimal expectedSalary;
    private LocalDate availableFrom;
    private Boolean isStarred;
    private Integer aiScore;
    private AiShortListStatus aiShortListStatus;
    private LocalDateTime withdrawnAt;

//    private List<ApplicationNoteResponse> notes;
    private String withdrawReason;

    private LocalDateTime appliedAt;

    private LocalDateTime updatedAt;
//    private ApplicationScreeningResponse screening;
}
