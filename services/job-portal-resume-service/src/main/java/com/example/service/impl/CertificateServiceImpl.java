package com.example.service.impl;

import com.example.dto.response.CertificateResponse;
import com.example.model.Certificate;
import com.example.model.Resume;
import com.example.payload.AddCertificateRequest;
import com.example.repository.CertificateRepository;
import com.example.repository.ResumeRepository;
import com.example.service.CertificateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CertificateServiceImpl implements CertificateService {

    private final CertificateRepository certificateRepository;
    private final ResumeRepository resumeRepository;

    @Override
    public CertificateResponse addCertificate(Long resumeId, Long candidateId, AddCertificateRequest req) throws Exception {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new Exception("Resume not found"));

        if (!resume.getCandidateId().equals(candidateId)) {
            throw new Exception("Resume not found by id");
        }

        Certificate certificate = Certificate.builder()
                .resume(resume)
                .certificateName(req.getCertificateName())
                .issuingOrganization(req.getIssuingOrganization())
                .issueDate(req.getIssueDate())
                .expirationDate(req.getExpirationDate())
                .credentialId(req.getCredentialId())
                .credentialUrl(req.getCredentialUrl())
                .description(req.getDescription())
                .displayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : 0)
                .build();

        Certificate saved = certificateRepository.save(certificate);
        return mapToResponse(saved);
    }

    @Override
    public List<CertificateResponse> getCertificates(Long resumeId) {
        return certificateRepository.findByResumeIdOrderByDisplayOrderAsc(resumeId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public CertificateResponse updateCertificate(Long certificateId, Long resumeId, Long candidateId, AddCertificateRequest req) throws Exception {
        Certificate certificate = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new Exception("Certificate not found"));

        if (!certificate.getResume().getId().equals(resumeId)) {
            throw new Exception("Certificate not found for this resume");
        }
        if (!certificate.getResume().getCandidateId().equals(candidateId)) {
            throw new Exception("Resume not found by id");
        }

        certificate.setCertificateName(req.getCertificateName());
        certificate.setIssuingOrganization(req.getIssuingOrganization());
        certificate.setIssueDate(req.getIssueDate());
        certificate.setExpirationDate(req.getExpirationDate());
        certificate.setCredentialId(req.getCredentialId());
        certificate.setCredentialUrl(req.getCredentialUrl());
        certificate.setDescription(req.getDescription());
        certificate.setDisplayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : certificate.getDisplayOrder());

        Certificate updated = certificateRepository.save(certificate);
        return mapToResponse(updated);
    }

    @Override
    public void deleteCertificate(Long certificateId, Long resumeId, Long candidateId) throws Exception {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new Exception("Resume not found"));

        if (!resume.getCandidateId().equals(candidateId)) {
            throw new Exception("Resume not found by id");
        }

        Certificate certificate = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new Exception("Certificate not found"));

        if (!certificate.getResume().getId().equals(resumeId)) {
            throw new Exception("Certificate not found for this resume");
        }

        certificateRepository.delete(certificate);
    }

    private CertificateResponse mapToResponse(Certificate certificate) {
        return CertificateResponse.builder()
                .id(certificate.getId())
                .certificateName(certificate.getCertificateName())
                .issuingOrganization(certificate.getIssuingOrganization())
                .issueDate(certificate.getIssueDate())
                .expirationDate(certificate.getExpirationDate())
                .credentialId(certificate.getCredentialId())
                .credentialUrl(certificate.getCredentialUrl())
                .description(certificate.getDescription())
                .displayOrder(certificate.getDisplayOrder())
                .build();
    }
}
