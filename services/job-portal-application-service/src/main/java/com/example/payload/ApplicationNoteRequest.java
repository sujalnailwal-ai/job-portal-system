package com.example.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationNoteRequest {
    @NotBlank(message = "Note Content is Required")
    @Size(max = 2000 ,message = "Note must not exceed 2000 characters")
    private String content;
}
