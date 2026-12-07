package com.example.controller;

import com.example.dto.response.ApiResponse;
import com.example.dto.response.JobCategoryResponse;
import com.example.payload.JobCategoryRequest;
import com.example.service.JobCategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/job-categories")
public class JobCategoryController {

    private final JobCategoryService jobCategoryService;

    @PostMapping
    public ResponseEntity<JobCategoryResponse> createCategory(
            @RequestBody @Valid JobCategoryRequest request
            ) throws Exception {
        return  ResponseEntity.status(HttpStatus.CREATED)
                .body(jobCategoryService.createCategory(request));
    }


    @GetMapping
    public ResponseEntity<List<JobCategoryResponse>> getAllCategories(){
        return ResponseEntity.ok(jobCategoryService.getAllCategories());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobCategoryResponse> getCategoryById(
            @PathVariable("id") Long id
    ) throws Exception {
        return ResponseEntity.ok(jobCategoryService.getCategoryById(id));
    }


    @PutMapping("/{id}")
    public ResponseEntity<JobCategoryResponse> updateCategory(
            @PathVariable("id") Long id,
            @RequestBody @Valid JobCategoryRequest req
    ) throws Exception {
        return ResponseEntity.ok(jobCategoryService.updateCategory(id,req));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteCategory(
            @PathVariable("id") Long id
    ) throws Exception {
        jobCategoryService.deleteCategory(id);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Category deleted Successfully",true
                )
        );
    }






}
