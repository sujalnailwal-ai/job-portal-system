package com.example.controller;

import com.example.dto.response.ApiResponse;
import com.example.dto.response.AwardResponse;
import com.example.model.Resume;
import com.example.payload.AddAwardRequest;
import com.example.repository.ResumeRepository;
import com.example.service.AwardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/resume/{resumeId}/awards")
public class AwardController {

    private final AwardService awardService;
    private final ResumeRepository resumeRepository;

    @PostMapping
    public ResponseEntity<AwardResponse> addAward(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @RequestBody @Valid AddAwardRequest req
    ) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(awardService.addAward(resumeId, candidateId, req));
    }

    @GetMapping
    public ResponseEntity<List<AwardResponse>> getAwards(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId
    ) {
        assertOwner(resumeId, candidateId);
        return ResponseEntity.ok(awardService.getAwards(resumeId));
    }

    private void assertOwner(Long resumeId, Long candidateId) {
        Resume resume = resumeRepository.findById(resumeId)
                .filter(r -> Boolean.TRUE.equals(r.getIsActive()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume not found"));
        if (!resume.getCandidateId().equals(candidateId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to access this resume");
        }
    }

    @PutMapping("/{awardId}")
    public ResponseEntity<AwardResponse> updateAward(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @PathVariable("awardId") Long awardId,
            @RequestBody @Valid AddAwardRequest req
    ) throws Exception {
        return ResponseEntity.ok(awardService.updateAward(awardId, resumeId, candidateId, req));
    }

    @DeleteMapping("/{awardId}")
    public ResponseEntity<ApiResponse> deleteAward(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @PathVariable("awardId") Long awardId
    ) throws Exception {
        awardService.deleteAward(awardId, resumeId, candidateId);
        return ResponseEntity.ok(new ApiResponse("Deleted Successfully", true));
    }
}
