package com.example.controller;

import com.example.dto.WorkExperienceResponse;
import com.example.dto.response.ApiResponse;
import com.example.model.Resume;
import com.example.payload.AddWorkExperience;
import com.example.repository.ResumeRepository;
import com.example.service.WorkExperienceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/resume/{resumeId}/work-experiences")
public class WorkExperienceController {

    private final WorkExperienceService workExperienceService;
    private final ResumeRepository resumeRepository;

    @PostMapping
    public ResponseEntity<WorkExperienceResponse> addWorkExperience(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @RequestBody @Valid AddWorkExperience req
    ) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(workExperienceService.addWorkExperience(resumeId, candidateId, req));
    }

    @GetMapping
    public ResponseEntity<List<WorkExperienceResponse>> getWorkExperiences(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId
    ) {
        assertOwner(resumeId, candidateId);
        return ResponseEntity.ok(workExperienceService.getWorkExperiences(resumeId));
    }

    private void assertOwner(Long resumeId, Long candidateId) {
        Resume resume = resumeRepository.findById(resumeId)
                .filter(r -> Boolean.TRUE.equals(r.getIsActive()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume not found"));
        if (!resume.getCandidateId().equals(candidateId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to access this resume");
        }
    }



    @PutMapping("/{workExperienceId}")
    public ResponseEntity<WorkExperienceResponse> updateWorkExperience(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @PathVariable("workExperienceId") Long workExperienceId,
            @RequestBody @Valid AddWorkExperience req
    ) throws Exception {
        return ResponseEntity.ok(workExperienceService.updateWorkExperience(resumeId, workExperienceId,candidateId, req));
    }



    @DeleteMapping("/{workExperienceId}")
    public ResponseEntity<ApiResponse> deleteWorkExperience(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @PathVariable("workExperienceId") Long workExperienceId
    ) throws Exception {
        workExperienceService.deleteWorkExperience(resumeId, workExperienceId, candidateId);
        return ResponseEntity.ok(new ApiResponse("Deleted Successfully",true));
    }
}
