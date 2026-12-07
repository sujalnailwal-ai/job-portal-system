package com.example.service;


import com.example.dto.response.JobCategoryResponse;
import com.example.model.JobCategory;
import com.example.payload.JobCategoryRequest;

import java.util.List;

public interface JobCategoryService {
    JobCategoryResponse createCategory(JobCategoryRequest req) throws Exception;
    List<JobCategoryResponse> getAllCategories();
    JobCategoryResponse updateCategory(Long id,JobCategoryRequest req) throws Exception;
    JobCategoryResponse getCategoryById(Long id) throws Exception;
    void deleteCategory(Long id) throws Exception;
    JobCategory getCategoryEntityById(Long id) throws Exception;
}
