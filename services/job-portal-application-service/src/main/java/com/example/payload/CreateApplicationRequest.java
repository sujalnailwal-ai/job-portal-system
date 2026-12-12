package com.example.payload;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateApplicationRequest {

    @NotNull(message = "Job Id is required")
    private Long jobId;

    @NotNull(message = "Company Id is required")
    private Long companyId;

    @NotNull(message = "Employer Id is required")
    private Long employerId;

    @NotNull(message = "Resume Id is required")
    private Long resumeId;

    @Size(max= 3000,message = "Cover letter must not exceed 3000 characters")
    private String coverLetter;

    @DecimalMin(value = "0.0", message = "Expected Salary must not be negative")
    private BigDecimal expectedSalary;

    private LocalDate availableFrom;


}
