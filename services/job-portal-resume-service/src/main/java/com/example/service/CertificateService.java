package com.example.service;

import com.example.dto.response.CertificateResponse;
import com.example.payload.AddCertificateRequest;

import java.util.List;

public interface CertificateService {

    CertificateResponse addCertificate(Long resumeId, Long candidateId, AddCertificateRequest req) throws Exception;
    List<CertificateResponse> getCertificates(Long resumeId);
    CertificateResponse updateCertificate(Long certificateId, Long resumeId, Long candidateId, AddCertificateRequest req) throws Exception;
    void deleteCertificate(Long certificateId, Long resumeId, Long candidateId) throws Exception;

}
