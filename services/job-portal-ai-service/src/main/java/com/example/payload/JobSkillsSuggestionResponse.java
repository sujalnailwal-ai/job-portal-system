package com.example.payload;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobSkillsSuggestionResponse {
    private List<String> requiredSkills;
    private List<String> niceToHaveSkills;

    @Builder.Default
    private LocalDateTime generatedAt = LocalDateTime.now();
}
