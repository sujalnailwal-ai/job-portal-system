package com.example.payload;

import com.example.domain.ResumeTemplate;
import com.example.domain.ResumeVisibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateResumeRequest {

    @NotBlank(message = "Resume title is required")
    private String title;

    @NotNull
    private ResumeTemplate template;
    @NotNull
    private ResumeVisibility visibility;
    private Boolean isDefault;
}
