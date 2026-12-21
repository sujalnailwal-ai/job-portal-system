package com.example.repository;

import com.example.domain.CompanyStatus;
import com.example.domain.CompanyType;
import com.example.domain.IndustryType;
import com.example.model.Company;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company,Long> {
    
    Optional<Company> findByOwnerId(Long ownerId);

    boolean existsByOwnerId(Long ownerId);

    boolean existsByName(String name);

    boolean existsBySlug(String slug);

    boolean existsByRegistrationNumber(String registrationNumber);

    @Query(
            "select c from Company c where "+
            "(:companyType is null or c.companyType = :companyType) and"+
            "(:industryType is null or c.industryType = :industryType) and" +
            "(:companyStatus is null or c.companyStatus = :companyStatus)"
    )
    Page<Company> findByFilters(@Param("companyType") CompanyType companyType,
                                @Param("industryType") IndustryType industryType,
                                @Param("companyStatus") CompanyStatus companyStatus,
                                Pageable pageable);

    boolean getByName(String name);
}
