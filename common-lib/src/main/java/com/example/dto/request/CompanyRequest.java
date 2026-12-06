package com.example.dto.request;

import com.example.domain.CompanySize;
import com.example.domain.CompanyStatus;
import com.example.domain.CompanyType;
import com.example.domain.IndustryType;
import com.example.dto.response.SocialLinkResponse;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyRequest {

    @NotBlank(message = "Company name is required")
    private String name;



    private String tagLine;
    private String description;
    private String logoUrl;
    private String coverImageUrl;

    @Pattern(regexp = "^(https?://).*",message = "Enter Valid url")
    private String website;

    @Email(message = "Enter Valid Email")
    private String email;

    private String phone;


    @Min(value = 1800, message = "Enter valid year")
    @Max(value = 2100, message = "Enter valid year")
    private Integer foundedYear;

    @NotNull(message = "Company Type is required")
    private CompanySize companySize;

    @NotNull(message = "Company Type is required")
    private CompanyType companyType;

    @NotNull(message = "Industry Type is required")
    private IndustryType industryType;

    @NotNull(message = "Company Status is required")
    private CompanyStatus companyStatus;

    private String registrationNumber;


    private List<SocialLinkResponse> socialLinks;




}
