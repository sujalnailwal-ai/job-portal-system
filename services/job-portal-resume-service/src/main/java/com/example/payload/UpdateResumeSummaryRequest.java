package com.example.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateResumeSummaryRequest {
    @NotBlank(message = "Summary is required")
    @Size(max = 5000, message = "Summary must be at most 5000 characters")
    private String summary;
}
