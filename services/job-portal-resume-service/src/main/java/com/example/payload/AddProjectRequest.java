package com.example.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddProjectRequest {

    @NotBlank(message = "Project title is required")
    @Size(max = 200, message = "Project title must not exceed 200 characters")
    private String title;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    private List<String> technologies;


    @Pattern(regexp = "^(https?://).",message ="Project URl must be Valid" )
    private String projectUrl;

    @Pattern(regexp = "^(https?://).", message = "Source code URL must be Valid")
    private String sourceCodeUrl;

    private LocalDate startDate;

    private LocalDate endDate;

    private Boolean isOngoing = false;

    private Integer displayOrder;

}
