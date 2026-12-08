package com.example.service;

import com.example.dto.response.JobTagResponse;
import com.example.model.JobTag;
import com.example.payload.JobTagRequest;

import java.util.List;
import java.util.Set;

public interface JobTagService {

     JobTagResponse createTag(JobTagRequest req) throws Exception;
     List<JobTagResponse> getAllTags();
     JobTagResponse getById(Long id) throws Exception;
     JobTagResponse updateTag(Long id,JobTagRequest request) throws Exception;
     void deleteTag(Long id) throws Exception;
     JobTag getTagEntityById(Long id) throws Exception;
     Set<JobTag> getTagsByIds(Set<Long> ids) throws Exception;
}
