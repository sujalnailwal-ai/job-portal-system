package com.example.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class JobDescriptionRequest {

    @NotBlank
    private String title;

    private String companyName;
    private String location;
    private String jobType;
    private String workMode;
    private String experienceLevel;
    private String salaryRange;
    private List<String> skills;
    private String responsibilities;
    private String requirements;
    private String benefits;
}
