package com.example.controller;

import com.example.dto.request.JobRequest;
import com.example.dto.response.ApiResponse;
import com.example.dto.response.JobResponse;
import com.example.payload.JobSearchRequest;
import com.example.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    @PostMapping
    public ResponseEntity<JobResponse> createJob(
            @RequestHeader("X-User-Id") Long employerId,
            @RequestBody @Valid JobRequest request
    ) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jobService.createJob(employerId,request));

    }


    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> getJobById(
            @PathVariable("id") Long id
    ) throws Exception {

        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @GetMapping
    public ResponseEntity<Page<JobResponse>> getJobs(
            @ModelAttribute JobSearchRequest req,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        req.setJobStatus(com.example.domain.JobStatus.OPEN);
        int safeSize = Math.min(Math.max(size, 1), 100);
        return ResponseEntity.ok(jobService.getJobs(req, PageRequest.of(Math.max(page, 0), safeSize)));
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<Page<JobResponse>> getJobsByCompany(
            @PathVariable("companyId") Long companyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        int safeSize = Math.min(Math.max(size, 1), 100);
        return ResponseEntity.ok(jobService.getJobsByCompany(companyId, PageRequest.of(Math.max(page, 0), safeSize)));
    }

    @GetMapping("/admin")
    public ResponseEntity<Page<JobResponse>> getAllJobsAdmin(
            @RequestHeader(value = "X-User-Role", required = false) String roles,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        boolean isAdmin = roles != null && Arrays.stream(roles.split(","))
                .map(String::trim)
                .anyMatch("ROLE_ADMIN"::equals);
        if (!isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
        }
        int safeSize = Math.min(Math.max(size, 1), 100);
        return ResponseEntity.ok(jobService.getAllJobsAdmin(PageRequest.of(Math.max(page, 0), safeSize)));
    }


    @PutMapping("/{id}")
    public ResponseEntity<JobResponse> updateJob(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long employerId,
            @RequestBody @Valid JobRequest req
    ) throws Exception {
        return ResponseEntity.ok(jobService.updateJob(id,employerId,req));
    }

    @PatchMapping("/{id}/publish")
    public ResponseEntity<JobResponse> publishJob(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long employerId
    ) throws Exception {
        return ResponseEntity.ok(jobService.publishJob(id, employerId));
    }

    @PatchMapping("/{id}/close")
    public ResponseEntity<JobResponse> closeJob(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long employerId
    ) throws Exception {
        return ResponseEntity.ok(jobService.closeJob(id, employerId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteJob(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long employerId
    ) throws Exception {
        jobService.deleteJob(id,employerId);
        return ResponseEntity.ok(new ApiResponse("Job Deleted Successfully",true));
    }






}
