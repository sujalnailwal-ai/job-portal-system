package com.example.service;

import com.example.dto.response.SavedJobResponse;
import com.example.payload.SaveJobRequest;

import java.util.List;

public interface SavedJobService {
    SavedJobResponse saveJob(Long candidateId, SaveJobRequest req);
    void unSaveJob(Long candidateId,Long savedJobId);
    List<SavedJobResponse> getSavedJobs(Long candidateId);
    boolean isSaved(Long candidateId,Long jobId);
}
