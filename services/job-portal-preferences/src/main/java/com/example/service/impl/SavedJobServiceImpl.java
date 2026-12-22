package com.example.service.impl;

import com.example.client.JobServiceClient;
import com.example.dto.response.JobResponse;
import com.example.dto.response.SavedJobResponse;
import com.example.model.SavedJob;
import com.example.payload.SaveJobRequest;
import com.example.repository.SavedJobRepository;
import com.example.service.SavedJobService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor
public class SavedJobServiceImpl implements SavedJobService {

    private final SavedJobRepository repository;
    private final JobServiceClient jobServiceClient;


    @Override
    @Transactional
    public SavedJobResponse saveJob(Long candidateId, SaveJobRequest req) {
        if (req == null || req.getJobId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Job id is required");
        }

        if (repository.existsByCandidateIdAndJobId(candidateId, req.getJobId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Job already saved");
        }

        JobResponse job = jobServiceClient.getJobById(req.getJobId());

        SavedJob savedJob = SavedJob.builder()
                .candidateId(candidateId)
                .jobId(req.getJobId())
                .build();

        try {
            return toResponse(repository.save(savedJob), job);
        } catch (DataIntegrityViolationException ex) {
            // Handles race condition when the same job is saved twice concurrently.
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Job already saved");
        }
    }

    @Override
    @Transactional
    public void unSaveJob(Long candidateId, Long savedJobId) {
        SavedJob savedJob = repository.findById(savedJobId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saved job not found"));

        if (!savedJob.getCandidateId().equals(candidateId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to delete this saved job");
        }

        repository.delete(savedJob);
    }

    @Override
    public Page<SavedJobResponse> getSavedJobs(Long candidateId, Pageable pageable) {
        Map<Long, JobResponse> jobCache = new HashMap<>();
        return repository.findByCandidateId(candidateId, pageable)
                .map(savedJob -> {
                    JobResponse job = jobCache.computeIfAbsent(
                            savedJob.getJobId(),
                            jobServiceClient::getJobByIdOrNull
                    );
                    return toResponse(savedJob, job);
                });
    }

    @Override
    public boolean isSaved(Long candidateId, Long jobId) {
        return repository.existsByCandidateIdAndJobId(candidateId, jobId);
    }

    private SavedJobResponse toResponse(SavedJob savedJob, JobResponse job) {
        return SavedJobResponse.builder()
                .id(savedJob.getId())
                .candidateId(savedJob.getCandidateId())
                .jobId(savedJob.getJobId())
                .job(job)
                .savedAt(savedJob.getSavedAt())
                .build();
    }
}
