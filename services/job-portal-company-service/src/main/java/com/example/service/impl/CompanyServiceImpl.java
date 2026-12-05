package com.example.service.impl;

import com.example.domain.CompanyStatus;
import com.example.domain.CompanyType;
import com.example.domain.IndustryType;
import com.example.dto.requset.CompanyRequest;
import com.example.dto.response.CompanyResponse;
import com.example.dto.response.SocialLinkResponse;
import com.example.mapper.CompanyMapper;
import com.example.model.Company;
import com.example.model.SocialLink;
import com.example.repository.CompanyRepository;
import com.example.service.CompanyService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService {


    private final CompanyRepository companyRepository;

    @Override
    public CompanyResponse createCompany(Long ownerId, CompanyRequest req) throws Exception {
        if (companyRepository.existsByOwnerId(ownerId)){
            throw new Exception("Already Registered Company Only One Company Allowed");
        }
        if(companyRepository.existsByName(req.getName())){
            throw new Exception("Company already exist with this name");
        }
        if (req.getRegistrationNumber()!=null&&
                companyRepository.existsByRegistrationNumber(req.getRegistrationNumber())){
            throw new Exception("Company already exist with this registration Num");
        }

        String slug = generateUniqueSlug(req.getName());

        Company company = Company.builder()
                .name(req.getName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .slug(slug)
                .tagLing(req.getTagLine())
                .description(req.getDescription())
                .logoUrl(req.getLogoUrl())
                .coverImageUrl(req.getCoverImageUrl())
                .website(req.getWebsite())
                .foundedYear(req.getFoundedYear())
                .companySize(req.getCompanySize())
                .companyType(req.getCompanyType())
                .industryType(req.getIndustryType())
                .companyStatus(req.getCompanyStatus())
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
                .replaceAll("[^a-z0-9\\s-]","")
                .trim().replaceAll("[\\s-]","-");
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
            new Exception("Company Not Found")
        );

        return CompanyMapper.toResponse(company);

    }

    @Override
    public List<CompanyResponse> getAllCompanies(CompanyType companyType,
                                                 CompanyStatus companyStatus,
                                                 IndustryType industryType) {
         return companyRepository.findByFilters(companyType,industryType,companyStatus).stream()
                 .map(CompanyMapper::toResponse).toList();

    }

    @Override
    public CompanyResponse updateCompany(Long ownerId,
                                         Long companyId,
                                         CompanyRequest companyRequest) throws Exception {
        Company company = getCompanyEntityById(companyId);
        if(!company.getName().equals(companyRequest.getName())&&
        companyRepository.getByName(companyRequest.getName())){
            throw new Exception("Company name already exist");
        }
        if (companyRequest.getRegistrationNumber()!=null&&
        companyRepository.existsByRegistrationNumber(companyRequest.getRegistrationNumber())){
            throw new Exception("Choose a different registration number");
        }
        company.setName(companyRequest.getName());
        company.setTagLing(companyRequest.getTagLine());
        company.setDescription(companyRequest.getDescription());
        company.setLogoUrl(companyRequest.getLogoUrl());
        company.setCoverImageUrl(companyRequest.getCoverImageUrl());
        company.setWebsite(company.getWebsite());
        company.setEmail(companyRequest.getEmail());
        company.setPhone(companyRequest.getPhone());
        company.setFoundedYear(companyRequest.getFoundedYear());
        company.setCompanySize(companyRequest.getCompanySize());
        company.setCompanyStatus(companyRequest.getCompanyStatus());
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
            throw new Exception("you are not the owner");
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
                new Exception("Company not found"));
    }
}
