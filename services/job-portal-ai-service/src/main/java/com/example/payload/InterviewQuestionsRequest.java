package com.example.payload;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class InterviewQuestionsRequest {

    @NotBlank(message = "Job title is required")
    private String title;

    private String experienceLevel;
    private List<String> skills;
    private String jobDescription;

    @Min(1)
    @Max(15)
    private Integer questionCount = 6;
}
