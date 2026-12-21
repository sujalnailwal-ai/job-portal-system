package com.example.controller;


import com.example.dto.response.ApiResponse;
import com.example.dto.response.JobTagResponse;
import com.example.payload.JobTagRequest;
import com.example.service.JobTagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/job-tags")
public class JobTagController {


    private final JobTagService jobTagService;

    @PostMapping
    public ResponseEntity<JobTagResponse> createJobTag(
            @RequestHeader(value = "X-User-Role", required = false) String roles,
            @RequestBody @Valid JobTagRequest req
            ) throws Exception {
        requireAdmin(roles);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jobTagService.createTag(req));
    }

    @GetMapping
    public ResponseEntity<List<JobTagResponse>> getAllJobTags(){
        return ResponseEntity.ok(jobTagService.getAllTags());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobTagResponse> getTagById(
            @PathVariable("id") Long id
    ) throws Exception {
        return ResponseEntity.ok(jobTagService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobTagResponse> updateTag(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Role", required = false) String roles,
            @RequestBody @Valid JobTagRequest request
    ) throws Exception {
        requireAdmin(roles);
        return ResponseEntity.ok(jobTagService.updateTag(id,request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteTag(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Role", required = false) String roles
    ) throws Exception {
        requireAdmin(roles);
        jobTagService.deleteTag(id);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Job Tag Deleted successfully",true
                )
        );
    }

    private void requireAdmin(String roles) {
        boolean isAdmin = roles != null && Arrays.stream(roles.split(","))
                .map(String::trim)
                .anyMatch("ROLE_ADMIN"::equals);
        if (!isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
        }
    }



}
