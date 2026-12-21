package com.example.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class JobSkillsSuggestionRequest {

    @NotBlank(message = "Job title is required")
    private String title;

    private String experienceLevel;
    private String industry;
    private String description;
    private List<String> existingSkills;
}
