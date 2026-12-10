package com.example.payload;

import com.example.domain.JobType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AddWorkExperience {

    @NotBlank(message = "Company Name is Required")
    private String companyName;

    private String companyLogoUrl;

    @NotBlank(message = "Job Title is Required")
    private String jobTitle;


    private JobType employmentTime;

    private String location;

    private String description;

    @NotNull(message = "Start Date is Required")
    private LocalDate startedDate;

    private LocalDate endDate;


    private Boolean isCurrentJob = false;


    private List<String> technologies;


    private Integer displayOrder;


}
