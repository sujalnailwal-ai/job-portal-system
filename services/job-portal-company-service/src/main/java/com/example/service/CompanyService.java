package com.example.service;

import com.example.domain.CompanyStatus;
import com.example.domain.CompanyType;
import com.example.domain.IndustryType;
import com.example.dto.request.CompanyRequest;
import com.example.dto.response.CompanyResponse;
import com.example.model.Company;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CompanyService {
    CompanyResponse createCompany(Long ownerId, CompanyRequest req) throws Exception;
    CompanyResponse getCompanyById(Long id) throws Exception;
    CompanyResponse getMyCompany(Long ownerId) throws Exception;
    Page<CompanyResponse> getAllCompanies(CompanyType companyType,
                                          CompanyStatus companyStatus,
                                          IndustryType industryType,
                                          Pageable pageable);
    CompanyResponse updateCompany(Long ownerId,Long companyId,CompanyRequest companyRequest) throws Exception;
    CompanyResponse verifyCompany(Long companyId) throws Exception;
    void deleteCompany(Long companyId,Long ownerId) throws Exception;
    CompanyResponse deactivateCompany(Long companyId) throws Exception;
    Company getCompanyEntityById(Long id) throws Exception;
}
