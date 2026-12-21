package com.example.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResumeImprovementRequest {

    @NotBlank(message = "Content to improve is required")
    private String content;

    private String section;
    private String targetJobTitle;
}
