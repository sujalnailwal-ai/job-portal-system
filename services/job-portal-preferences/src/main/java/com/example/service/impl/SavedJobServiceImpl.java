package com.example.service.impl;

import com.example.dto.response.SavedJobResponse;
import com.example.model.SavedJob;
import com.example.payload.SaveJobRequest;
import com.example.repository.SavedJobRepository;
import com.example.service.SavedJobService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;


@Service
@RequiredArgsConstructor
public class SavedJobServiceImpl implements SavedJobService {

    private final SavedJobRepository repository;


    @Override
    @Transactional
    public SavedJobResponse saveJob(Long candidateId, SaveJobRequest req) {
        if (req == null || req.getJobId() == null) {
            throw new IllegalArgumentException("Job id is required");
        }

        if (repository.existsByCandidateIdAndJobId(candidateId, req.getJobId())) {
            throw new IllegalStateException("Job already saved");
        }

        SavedJob savedJob = SavedJob.builder()
                .candidateId(candidateId)
                .jobId(req.getJobId())
                .build();

        return toResponse(repository.save(savedJob));
    }

    @Override
    @Transactional
    public void unSaveJob(Long candidateId, Long savedJobId) {
        SavedJob savedJob = repository.findById(savedJobId)
                .orElseThrow(() -> new IllegalArgumentException("Saved job not found"));

        if (!savedJob.getCandidateId().equals(candidateId)) {
            throw new IllegalArgumentException("Saved job not found");
        }

        repository.delete(savedJob);
    }

    @Override
    public List<SavedJobResponse> getSavedJobs(Long candidateId) {
        return repository.findByCandidateId(candidateId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public boolean isSaved(Long candidateId, Long jobId) {
        return repository.existsByCandidateIdAndJobId(candidateId, jobId);
    }

    private SavedJobResponse toResponse(SavedJob savedJob) {
        return SavedJobResponse.builder()
                .id(savedJob.getId())
                .candidateId(savedJob.getCandidateId())
                .jobId(savedJob.getJobId())
                .savedAt(savedJob.getSavedAt())
                .build();
    }
}
