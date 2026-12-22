package com.example.controller;

import com.example.dto.response.ApiResponse;
import com.example.dto.response.CertificateResponse;
import com.example.model.Resume;
import com.example.payload.AddCertificateRequest;
import com.example.repository.ResumeRepository;
import com.example.service.CertificateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/resume/{resumeId}/certificates")
public class CertificateController {

    private final CertificateService certificateService;
    private final ResumeRepository resumeRepository;

    @PostMapping
    public ResponseEntity<CertificateResponse> addCertificate(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @RequestBody @Valid AddCertificateRequest req
    ) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(certificateService.addCertificate(resumeId, candidateId, req));
    }

    @GetMapping
    public ResponseEntity<List<CertificateResponse>> getCertificates(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId
    ) {
        assertOwner(resumeId, candidateId);
        return ResponseEntity.ok(certificateService.getCertificates(resumeId));
    }

    private void assertOwner(Long resumeId, Long candidateId) {
        Resume resume = resumeRepository.findById(resumeId)
                .filter(r -> Boolean.TRUE.equals(r.getIsActive()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume not found"));
        if (!resume.getCandidateId().equals(candidateId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to access this resume");
        }
    }

    @PutMapping("/{certificateId}")
    public ResponseEntity<CertificateResponse> updateCertificate(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @PathVariable("certificateId") Long certificateId,
            @RequestBody @Valid AddCertificateRequest req
    ) throws Exception {
        return ResponseEntity.ok(certificateService.updateCertificate(certificateId, resumeId, candidateId, req));
    }

    @DeleteMapping("/{certificateId}")
    public ResponseEntity<ApiResponse> deleteCertificate(
            @RequestHeader("X-User-Id") Long candidateId,
            @PathVariable("resumeId") Long resumeId,
            @PathVariable("certificateId") Long certificateId
    ) throws Exception {
        certificateService.deleteCertificate(certificateId, resumeId, candidateId);
        return ResponseEntity.ok(new ApiResponse("Deleted Successfully", true));
    }
}
