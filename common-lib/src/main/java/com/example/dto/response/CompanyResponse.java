package com.example.dto.response;

import com.example.domain.CompanySize;
import com.example.domain.CompanyStatus;
import com.example.domain.CompanyType;
import com.example.domain.IndustryType;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyResponse {

    private Long id;
    private String name;
    private String slug;
    private String tagLine;
    private String description;
    private String logoUrl;
    private String coverImageUrl;
    private String website;
    private String email;
    private String phone;
    private Integer foundedYear;

    private CompanySize companySize;

    private CompanyType companyType;

    private IndustryType industryType;

    private CompanyStatus companyStatus;

    private String registrationNumber;

    private Long ownerId;

    private boolean active;

    private List<SocialLinkResponse> socialLinks;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;




}
