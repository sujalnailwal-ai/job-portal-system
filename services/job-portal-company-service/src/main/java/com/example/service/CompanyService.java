package com.example.service;

import com.example.domain.CompanyStatus;
import com.example.domain.CompanyType;
import com.example.domain.IndustryType;
import com.example.dto.requset.CompanyRequest;
import com.example.dto.response.CompanyResponse;
import com.example.model.Company;

import java.util.List;

public interface CompanyService {
    CompanyResponse createCompany(Long ownerId, CompanyRequest req) throws Exception;
    CompanyResponse getCompanyById(Long id) throws Exception;
    CompanyResponse getMyCompany(Long ownerId) throws Exception;
    List<CompanyResponse> getAllCompanies(CompanyType companyType,
                                          CompanyStatus companyStatus,
                                          IndustryType industryType);
    CompanyResponse updateCompany(Long ownerId,Long companyId,CompanyRequest companyRequest);
    CompanyResponse verifyCompany(Long companyId) throws Exception;
    void deleteCompany(Long companyId);
    CompanyResponse deactivateCompany(Long companyId);
    Company getCompanyEntityById(Long id) throws Exception;
}
