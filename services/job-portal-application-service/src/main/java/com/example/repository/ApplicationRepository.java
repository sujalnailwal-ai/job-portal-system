package com.example.repository;

import com.example.model.Application;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application,Long> , JpaSpecificationExecutor<Application> {
    Page<Application> findByCandidateId(Long candidateId, Pageable pageable);

    Page<Application> findByJobId(Long jobId, Pageable pageable);

    Page<Application> findByCompanyId(Long companyId, Pageable pageable);

    Page<Application> findByEmployerId(Long employerId, Pageable pageable);

    boolean existsByCandidateIdAndJobId(Long candidateId, Long jobId);

    Optional<Application> findByIdAndCandidateId(Long id, Long candidateId);

    Optional<Application> findByIdAndEmployerId(Long id, Long employerId);

    Optional<Application> findByIdAndCompanyId(Long id, Long companyId);
}
