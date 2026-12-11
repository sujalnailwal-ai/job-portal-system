package com.example.repository;

import com.example.model.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    List<Certificate> findByResumeIdOrderByDisplayOrderAsc(Long resumeId);
}
