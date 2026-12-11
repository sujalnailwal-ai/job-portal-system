package com.example.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddAwardRequest {

    @NotBlank(message = "Award title is required")
    @Size(max = 200, message = "Award title must not exceed 200 characters")
    private String awardTitle;

    @Size(max = 200, message = "Issuing organization must not exceed 200 characters")
    private String issuingOrganization;

    private LocalDate issueDate;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    private Integer displayOrder;

}
