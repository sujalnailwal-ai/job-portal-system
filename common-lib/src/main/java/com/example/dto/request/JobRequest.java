package com.example.dto.request;

import com.example.domain.ExperienceLevel;
import com.example.domain.JobType;
import com.example.domain.WorkMode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobRequest {

    @NotBlank(message = "Job Title is Required")
    private String title;

    @NotBlank(message = "Job Description is Required")
    private String description;

    @NotBlank(message = "Job Requirements are Required")
    private String requirements;
    private String responsibilities;
    private String benefits;

    @NotNull(message = "Category is Required")
    private Long categoryId;

    private Set<Long> skillIds;

    private Set<Long> tagIds;

    private String address;
    private String city;
    private String country;
    private String state;
    private String zipCode;

    @DecimalMin(value = "0.0",message = "Min salary must not be negative")
    private BigDecimal minSalary;
    @DecimalMin(value = "0.0",message = "Max salary must not be negative")
    private BigDecimal maxSalary;


    @NotNull(message = "Job Type is required")
    private JobType jobType;

    @NotNull(message = "Work Mode is Required")
    private WorkMode workMode;

    @NotNull(message = "Experience level is required")
    private ExperienceLevel experienceLevel;

    @Min(value = 1,message = "Openings must be atleast 1")
    private Integer openings = 1;

    private LocalDate applicationDeadline;
    private LocalDate expiresAt;

}
