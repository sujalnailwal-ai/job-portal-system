package com.example.controller;

import com.example.payload.ApplicationScreeningRequest;
import com.example.payload.ApplicationScreeningResponse;
import com.example.service.ApplicationAiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai/application")
public class ApplicationAiController {

    private final ApplicationAiService applicationAiService;

    @PostMapping("/screen")
    public ResponseEntity<ApplicationScreeningResponse> screenApplication(
            @RequestBody @Valid ApplicationScreeningRequest request
    ) {
        return ResponseEntity.ok(applicationAiService.screenApplication(request));
    }

    @PostMapping("/screen/by-ids")
    public ResponseEntity<ApplicationScreeningResponse> screenApplicationByIds(
            @RequestParam("jobId") Long jobId,
            @RequestParam("resumeId") Long resumeId,
            @RequestHeader("X-User-Id") Long candidateId
    ) {
        return ResponseEntity.ok(applicationAiService.screenApplicationByIds(jobId, resumeId, candidateId));
    }
}
