package com.example.payload;

import com.example.domain.ExperienceLevel;
import com.example.domain.JobStatus;
import com.example.domain.JobType;
import com.example.domain.WorkMode;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobSearchRequest {
    private String keyword;

    private Long categoryId;

    private List<Long> skillIds;

    private Set<Long> tagIds;

    private Long companyId;

    private String location;
    private BigDecimal minSalary;
    private BigDecimal maxSalary;
    private JobType jobType;
    private WorkMode workMode;
    private ExperienceLevel experienceLevel;
    private JobStatus jobStatus;
    private Integer minOpenings;
    private Integer maxOpenings;
}
