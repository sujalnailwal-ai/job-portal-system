package com.example.service;

import com.example.dto.response.SavedJobResponse;
import com.example.payload.SaveJobRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SavedJobService {
    SavedJobResponse saveJob(Long candidateId, SaveJobRequest req);
    void unSaveJob(Long candidateId,Long savedJobId);
    Page<SavedJobResponse> getSavedJobs(Long candidateId, Pageable pageable);
    boolean isSaved(Long candidateId,Long jobId);
}
