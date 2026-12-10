package com.example.dto;

import com.example.domain.JobType;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkExperienceResponse {

    private Long id;


    private String companyName;

    private String companyLogoUrl;


    private String jobTitle;


    private JobType employmentTime;

    private String location;

    private String description;


    private LocalDate startedDate;

    private LocalDate endDate;


    private Boolean isCurrentJob;


    private List<String> technologies;


    private Integer displayOrder;


}
