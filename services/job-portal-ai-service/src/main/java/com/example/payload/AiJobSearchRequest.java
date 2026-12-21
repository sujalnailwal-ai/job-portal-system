package com.example.payload;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AiJobSearchRequest {

    @NotBlank(message = "Search query is required")
    @Size(max = 500, message = "Search query must be 500 characters or fewer")
    private String query;

    @Min(1)
    @Max(20)
    private Integer limit = 10;

    private Boolean includeRanking = true;
}
