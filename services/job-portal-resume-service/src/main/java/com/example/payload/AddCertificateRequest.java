package com.example.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddCertificateRequest {

    @NotBlank(message = "Certificate name is required")
    @Size(max = 200, message = "Certificate name must not exceed 200 characters")
    private String certificateName;

    @Size(max = 200, message = "Issuing organization must not exceed 200 characters")
    private String issuingOrganization;

    private LocalDate issueDate;

    private LocalDate expirationDate;

    @Size(max = 100, message = "Credential ID must not exceed 100 characters")
    private String credentialId;

    @Size(max = 500, message = "Credential URL must not exceed 500 characters")
    private String credentialUrl;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    private Integer displayOrder;

}
