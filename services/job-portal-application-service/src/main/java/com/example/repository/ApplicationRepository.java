package com.example.repository;

import com.example.model.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application,Long> , JpaSpecificationExecutor<Application> {
    List<Application> findByCandidateId(Long candidateId);

    List<Application> findByJobId(Long jobId);

    List<Application> findByCompanyId(Long companyId);

    List<Application> findByEmployerId(Long employerId);

    boolean existsByCandidateIdAndJobId(Long candidateId, Long jobId);

    Optional<Application> findByIdAndCandidateId(Long id, Long candidateId);

    Optional<Application> findByIdAndEmployerId(Long id, Long employerId);

    Optional<Application> findByIdAndCompanyId(Long id, Long companyId);
}
