package com.example.controller;

import com.example.dto.response.ApiResponse;
import com.example.dto.response.EducationResponse;
import com.example.payload.AddEducationRequest;
import com.example.service.EducationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/resume/{resumeId}/educations")
public class EducationController {

    private final EducationService educationService;

    @PostMapping
    public ResponseEntity<EducationResponse> addEducation(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @RequestBody @Valid AddEducationRequest req
    ) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(educationService.addEducation(resumeId, candidateId, req));
    }

    @GetMapping
    public ResponseEntity<List<EducationResponse>> getEducations(
            @PathVariable("resumeId") Long resumeId
    ) {
        return ResponseEntity.ok(educationService.getEducations(resumeId));
    }

    @PutMapping("/{educationId}")
    public ResponseEntity<EducationResponse> updateEducation(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @PathVariable("educationId") Long educationId,
            @RequestBody @Valid AddEducationRequest req
    ) throws Exception {
        return ResponseEntity.ok(educationService.updateEducation(educationId, resumeId, candidateId, req));
    }

    @DeleteMapping("/{educationId}")
    public ResponseEntity<ApiResponse> deleteEducation(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @PathVariable("educationId") Long educationId
    ) throws Exception {
        educationService.deleteEducation(educationId, resumeId, candidateId);
        return ResponseEntity.ok(new ApiResponse("Deleted Successfully", true));
    }
}
