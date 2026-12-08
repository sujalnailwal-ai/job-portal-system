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

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/job-tags")
public class JobTagController {


    private final JobTagService jobTagService;

    @PostMapping
    public ResponseEntity<JobTagResponse> createJobTag(
            @RequestBody @Valid JobTagRequest req
            ) throws Exception {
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
            @RequestBody @Valid JobTagRequest request
    ) throws Exception {
        return ResponseEntity.ok(jobTagService.updateTag(id,request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteTag(
            @PathVariable("id") Long id
    ) throws Exception {
        jobTagService.deleteTag(id);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Job Tag Deleted successfully",true
                )
        );
    }



}
