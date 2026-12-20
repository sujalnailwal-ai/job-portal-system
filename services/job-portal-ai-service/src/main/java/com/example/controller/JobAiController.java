package com.example.controller;

import com.example.payload.AiTextResponse;
import com.example.payload.JobDescriptionRequest;
import com.example.service.JobAiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai/job")
public class JobAiController {

    private final JobAiService jobAiService;

    @PostMapping("/description")
    public ResponseEntity<AiTextResponse> generateJobDescription(
            @RequestBody @Valid JobDescriptionRequest request
    ) throws Exception {
        AiTextResponse description = jobAiService.generateJobDescription(request);
        return ResponseEntity.ok(description);
    }
}
