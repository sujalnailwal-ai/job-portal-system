package com.example.mapper;

import com.example.dto.response.CompanyResponse;
import com.example.dto.response.SocialLinkResponse;
import com.example.model.Company;
import com.example.model.SocialLink;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class CompanyMapper {

    public static CompanyResponse toResponse(Company company){
        List<SocialLinkResponse> socialLinkResponses = company.getSocialLinks()== null? Collections.emptyList()
                :company.getSocialLinks().stream()
                .map((CompanyMapper::toSocialLinkResponse))
                .toList();
                
        return CompanyResponse.builder()
                .id(company.getId())
                .name(company.getName())
                .slug(company.getSlug())
                .tagLine(company.getTagLing())
                .description(company.getDescription())
                .logoUrl(company.getLogoUrl())
                .coverImageUrl(company.getCoverImageUrl())
                .website(company.getWebsite())
                .email(company.getEmail())
                .phone(company.getPhone())
                .foundedYear(company.getFoundedYear())
                .companySize(company.getCompanySize())
                .companyType(company.getCompanyType())
                .industryType(company.getIndustryType())
                .companyStatus(company.getCompanyStatus())
                .registrationNumber(company.getRegistrationNumber())
                .ownerId(company.getOwnerId())
                .active(company.isActive())
                .socialLinks(socialLinkResponses)
                .createdAt(company.getCreatedAt())
                .updatedAt(company.getUpdatedAt())
                .build();


    }

    public static SocialLinkResponse toSocialLinkResponse(SocialLink socialLink) {
        return SocialLinkResponse.builder()
                .platform(socialLink.getPlatform())
                .url(socialLink.getUrl())
                .build();
    }


}
