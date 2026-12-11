package com.example.controller;

import com.example.dto.response.ApiResponse;
import com.example.dto.response.LanguageResponse;
import com.example.payload.AddLanguageRequest;
import com.example.service.LanguageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/resume/{resumeId}/languages")
public class LanguageController {

    private final LanguageService languageService;

    @PostMapping
    public ResponseEntity<LanguageResponse> addLanguage(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @RequestBody @Valid AddLanguageRequest req
    ) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(languageService.addLanguage(resumeId, candidateId, req));
    }

    @GetMapping
    public ResponseEntity<List<LanguageResponse>> getLanguages(
            @PathVariable("resumeId") Long resumeId
    ) {
        return ResponseEntity.ok(languageService.getLanguages(resumeId));
    }

    @PutMapping("/{languageId}")
    public ResponseEntity<LanguageResponse> updateLanguage(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @PathVariable("languageId") Long languageId,
            @RequestBody @Valid AddLanguageRequest req
    ) throws Exception {
        return ResponseEntity.ok(languageService.updateLanguage(languageId, resumeId, candidateId, req));
    }

    @DeleteMapping("/{languageId}")
    public ResponseEntity<ApiResponse> deleteLanguage(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @PathVariable("languageId") Long languageId
    ) throws Exception {
        languageService.deleteLanguage(languageId, resumeId, candidateId);
        return ResponseEntity.ok(new ApiResponse("Deleted Successfully", true));
    }
}
