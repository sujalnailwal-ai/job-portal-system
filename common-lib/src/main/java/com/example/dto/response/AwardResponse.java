package com.example.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AwardResponse {

    private Long id;

    private String awardTitle;

    private String issuingOrganization;

    private LocalDate issueDate;

    private String description;

    private Integer displayOrder;

}
