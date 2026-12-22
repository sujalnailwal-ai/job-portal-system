package com.example.controller;

import com.example.dto.response.ApiResponse;
import com.example.dto.response.EducationResponse;
import com.example.model.Resume;
import com.example.payload.AddEducationRequest;
import com.example.repository.ResumeRepository;
import com.example.service.EducationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/resume/{resumeId}/educations")
public class EducationController {

    private final EducationService educationService;
    private final ResumeRepository resumeRepository;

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
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId
    ) {
        assertOwner(resumeId, candidateId);
        return ResponseEntity.ok(educationService.getEducations(resumeId));
    }

    private void assertOwner(Long resumeId, Long candidateId) {
        Resume resume = resumeRepository.findById(resumeId)
                .filter(r -> Boolean.TRUE.equals(r.getIsActive()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume not found"));
        if (!resume.getCandidateId().equals(candidateId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to access this resume");
        }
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
