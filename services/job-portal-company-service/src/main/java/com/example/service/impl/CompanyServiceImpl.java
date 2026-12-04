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
        Company company=companyRepository.findById(id).orElseThrow(()->
                new Exception("Company not found"));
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
    public CompanyResponse updateCompany(Long ownerId, Long companyId, CompanyRequest companyRequest) {
        return null;
    }

    @Override
    public CompanyResponse verifyCompany(Long companyId) throws Exception {
//        Company company=companyRepository.findById(companyId)
//                .orElseThrow(()->new Exception("Company does not exist"));

        return null;



    }

    @Override
    public void deleteCompany(Long companyId) {

    }

    @Override
    public CompanyResponse deactivateCompany(Long companyId) {
        return null;
    }

    @Override
    public Company getCompanyEntityById(Long id) throws Exception {
        return companyRepository.findById(id).orElseThrow(()->
                new Exception("Company not found"));
    }
}
