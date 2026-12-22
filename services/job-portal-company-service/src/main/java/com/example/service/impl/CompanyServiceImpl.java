package com.example.service.impl;

import com.example.client.UserServiceClient;
import com.example.domain.CompanyStatus;
import com.example.domain.CompanyType;
import com.example.domain.IndustryType;
import com.example.domain.UserRole;
import com.example.dto.request.CompanyRequest;
import com.example.dto.response.CompanyResponse;
import com.example.dto.response.SocialLinkResponse;
import com.example.dto.response.UserResponse;
import com.example.mapper.CompanyMapper;
import com.example.model.Company;
import com.example.model.SocialLink;
import com.example.repository.CompanyRepository;
import com.example.service.CompanyService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService {


    private final CompanyRepository companyRepository;
    private final UserServiceClient userServiceClient;

    @Override
    public CompanyResponse createCompany(Long ownerId, CompanyRequest req) throws Exception {
        UserResponse user = userServiceClient.getActiveUserById(ownerId);
        if (user.getUserRole() != null && user.getUserRole() != UserRole.ROLE_EMPLOYER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only employers can create a company profile");
        }
        if (companyRepository.existsByOwnerId(ownerId)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already Registered Company Only One Company Allowed");
        }
        if(companyRepository.existsByName(req.getName())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Company already exist with this name");
        }
        if (req.getRegistrationNumber()!=null&&
                companyRepository.existsByRegistrationNumber(req.getRegistrationNumber())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Company already exist with this registration Num");
        }

        String slug = generateUniqueSlug(req.getName());

        Company company = Company.builder()
                .name(req.getName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .slug(slug)
                .tagLine(req.getTagLine())
                .description(req.getDescription())
                .logoUrl(req.getLogoUrl())
                .coverImageUrl(req.getCoverImageUrl())
                .website(req.getWebsite())
                .foundedYear(req.getFoundedYear())
                .companySize(req.getCompanySize())
                .companyType(req.getCompanyType())
                .industryType(req.getIndustryType())
                .companyStatus(CompanyStatus.PENDING_VERIFICATION)
                .registrationNumber(req.getRegistrationNumber())
                .ownerId(ownerId)
                .socialLinks(mapSocialLinks(req.getSocialLinks()))
                .build();
        companyRepository.save(company);

        return CompanyMapper.toResponse(company);

    }

    private List<SocialLink> mapSocialLinks(List<SocialLinkResponse> socialLinks) {
        if(socialLinks==null||socialLinks.isEmpty()){
            return new ArrayList<SocialLink>();
        }
        return socialLinks.stream()
                .map(e -> SocialLink.builder()
                        .platform(e.getPlatform())
                        .url(e.getUrl())
                        .build())
                .collect(Collectors.toList());

    }

    private String generateUniqueSlug(String name) {
        String base = name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("[\\s-]+", "-")
                .replaceAll("^-+|-+$", "");
        if(!companyRepository.existsBySlug(base)){
            return base;
        }
        int counter=1;
        while(companyRepository.existsBySlug(base+"-"+counter)){
            counter++;
        }
        return base + "-"+counter;
    }

    @Override
    public CompanyResponse getCompanyById(Long id) throws Exception {
        Company company=getCompanyEntityById(id);
        return CompanyMapper.toResponse(company);
    }

    @Override
    public CompanyResponse getMyCompany(Long ownerId) throws Exception {
        Company company = companyRepository.findByOwnerId(ownerId).orElseThrow(()->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Company Not Found")
        );

        return CompanyMapper.toResponse(company);

    }

    @Override
    public Page<CompanyResponse> getAllCompanies(CompanyType companyType,
                                                 CompanyStatus companyStatus,
                                                 IndustryType industryType,
                                                 Pageable pageable) {
        return companyRepository.findByFilters(companyType, industryType, companyStatus, pageable)
                .map(CompanyMapper::toResponse);
    }

    @Override
    public CompanyResponse updateCompany(Long ownerId,
                                         Long companyId,
                                         CompanyRequest companyRequest) throws Exception {
        Company company = getCompanyEntityById(companyId);
        assertOwner(company, ownerId);
        if(!company.getName().equals(companyRequest.getName())&&
        companyRepository.existsByName(companyRequest.getName())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Company name already exist");
        }
        if (companyRequest.getRegistrationNumber()!=null
                && !companyRequest.getRegistrationNumber().equals(company.getRegistrationNumber())
                && companyRepository.existsByRegistrationNumber(companyRequest.getRegistrationNumber())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Choose a different registration number");
        }
        company.setName(companyRequest.getName());
        company.setTagLine(companyRequest.getTagLine());
        company.setDescription(companyRequest.getDescription());
        company.setLogoUrl(companyRequest.getLogoUrl());
        company.setCoverImageUrl(companyRequest.getCoverImageUrl());
        company.setWebsite(companyRequest.getWebsite());
        company.setEmail(companyRequest.getEmail());
        company.setPhone(companyRequest.getPhone());
        company.setFoundedYear(companyRequest.getFoundedYear());
        company.setCompanySize(companyRequest.getCompanySize());
        company.setCompanyType(companyRequest.getCompanyType());
        company.setIndustryType(companyRequest.getIndustryType());
        company.setRegistrationNumber(companyRequest.getRegistrationNumber());
        company.setSocialLinks(mapSocialLinks(companyRequest.getSocialLinks()));

        return CompanyMapper.toResponse(companyRepository.save(company));
    }

    @Override
    public CompanyResponse verifyCompany(Long companyId) throws Exception {

        Company company=getCompanyEntityById(companyId);

        company.setVerified(true);
        company.setCompanyStatus(CompanyStatus.ACTIVE);

        return CompanyMapper.toResponse(companyRepository.save(company));

    }

    @Override
    @Transactional
    public void deleteCompany(Long companyId,Long ownerId) throws Exception {

        Company company=getCompanyEntityById(companyId);
        assertOwner(company,ownerId);
        companyRepository.delete(company);


    }

    private void assertOwner(Company company, Long ownerId) throws Exception {
        if(!company.getOwnerId().equals(ownerId)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "you are not the owner");
        }
    }

    @Override
    public CompanyResponse deactivateCompany(Long companyId) throws Exception {

        Company company=getCompanyEntityById(companyId);

        company.setVerified(false);
        company.setCompanyStatus(CompanyStatus.SUSPENDED);
        return CompanyMapper.toResponse(companyRepository.save(company));

    }

    @Override
    public Company getCompanyEntityById(Long id) throws Exception {
        return companyRepository.findById(id).orElseThrow(()->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Company not found"));
    }
}
