package com.example.controller;

import com.example.dto.response.ApiResponse;
import com.example.dto.response.SavedJobResponse;
import com.example.payload.SaveJobRequest;
import com.example.service.SavedJobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/preferences/saved-jobs")
public class SavedJobController {

    private final SavedJobService savedJobService;

    @PostMapping
    public ResponseEntity<SavedJobResponse> saveJob(
            @RequestHeader("X-User-Id") Long candidateId,
            @RequestBody @Valid SaveJobRequest req
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedJobService.saveJob(candidateId, req));
    }

    @GetMapping
    public ResponseEntity<List<SavedJobResponse>> getSavedJobs(
            @RequestHeader("X-User-Id") Long candidateId
    ) {
        return ResponseEntity.ok(savedJobService.getSavedJobs(candidateId));
    }

    @GetMapping("/check/{jobId}")
    public ResponseEntity<Boolean> isSaved(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("jobId") Long jobId
    ) {
        return ResponseEntity.ok(savedJobService.isSaved(candidateId, jobId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> unSaveJob(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("id") Long savedJobId
    ) {
        savedJobService.unSaveJob(candidateId, savedJobId);
        return ResponseEntity.ok(new ApiResponse("Saved Job Deleted Successfully", true));
    }
}
