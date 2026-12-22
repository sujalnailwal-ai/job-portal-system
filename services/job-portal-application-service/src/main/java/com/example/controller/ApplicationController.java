package com.example.controller;

import com.example.domain.ApplicationStatus;
import com.example.dto.response.ApiResponse;
import com.example.dto.response.ApplicationResponse;
import com.example.payload.CompanyApplicationFilterRequest;
import com.example.payload.CreateApplicationRequest;
import com.example.payload.WithdrawApplicationRequest;
import com.example.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping
    public ResponseEntity<ApplicationResponse> createApplication(
            @RequestHeader("X-User-Id") Long candidateId,
            @RequestBody @Valid CreateApplicationRequest request
    ) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.createApplication(candidateId, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponse> getApplicationById(
            @PathVariable("id") Long id,
            @RequestHeader("X-User-Id") Long requesterId
    ) throws Exception {
        return ResponseEntity.ok(applicationService.getApplicationById(id, requesterId));
    }

    @GetMapping("/my")
    public ResponseEntity<Page<ApplicationResponse>> getMyApplications(
            @RequestHeader("X-User-Id") Long candidateId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        return ResponseEntity.ok(applicationService.getMyApplications(candidateId, PageRequest.of(Math.max(page, 0), safeSize)));
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<Page<ApplicationResponse>> getApplicationsForCompany(
            @PathVariable("companyId") Long companyId,
            @RequestHeader("X-User-Id") Long employerId,
            @ModelAttribute CompanyApplicationFilterRequest req,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
            ) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        return ResponseEntity.ok(applicationService.getApplicationsForCompany(companyId, employerId, req, PageRequest.of(Math.max(page, 0), safeSize)));
    }

    @GetMapping("/job/{jobId}")
    public ResponseEntity<Page<ApplicationResponse>> getApplicationsForJob(
            @PathVariable("jobId") Long jobId,
            @RequestHeader("X-User-Id") Long employerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        return ResponseEntity.ok(applicationService.getApplicationsForJob(jobId, employerId, PageRequest.of(Math.max(page, 0), safeSize)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApplicationResponse> updateStatus(
            @PathVariable("id") Long id,
            @RequestHeader("X-User-Id") Long employerId,
            @RequestParam ApplicationStatus status
    ) throws Exception {
        return ResponseEntity.ok(applicationService.updateStatus(id, employerId, status));
    }

    @PatchMapping("/{id}/withdraw")
    public ResponseEntity<ApplicationResponse> withdrawApplication(
            @PathVariable("id") Long id,
            @RequestHeader("X-User-Id") Long candidateId,
            @RequestBody(required = false) WithdrawApplicationRequest request
    ) throws Exception {
        return ResponseEntity.ok(applicationService.withdrawApplication(id, candidateId, request));
    }

    @PatchMapping("/{id}/star")
    public ResponseEntity<ApplicationResponse> toggleStar(
            @PathVariable("id") Long id,
            @RequestHeader("X-User-Id") Long employerId
    ) throws Exception {
        return ResponseEntity.ok(applicationService.toggleStar(id, employerId));
    }

    @PostMapping("/{id}/rescreen")
    public ResponseEntity<ApplicationResponse> rescreenApplication(
            @PathVariable("id") Long id,
            @RequestHeader("X-User-Id") Long employerId
    ) throws Exception {
        return ResponseEntity.ok(applicationService.rescreenApplication(id, employerId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteApplication(
            @PathVariable("id") Long id,
            @RequestHeader("X-User-Id") Long candidateId
    ) throws Exception {
        applicationService.deleteApplication(id, candidateId);
        return ResponseEntity.ok(new ApiResponse("Application Deleted Successfully", true));
    }
}
