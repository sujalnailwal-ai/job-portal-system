package com.example.service.impl;

import com.example.client.UserServiceClient;
import com.example.domain.CompanyStatus;
import com.example.domain.UserRole;
import com.example.domain.UserStatus;
import com.example.dto.request.CompanyRequest;
import com.example.dto.response.CompanyResponse;
import com.example.dto.response.UserResponse;
import com.example.model.Company;
import com.example.repository.CompanyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanyServiceImplTest {

    @Mock
    private CompanyRepository companyRepository;
    @Mock
    private UserServiceClient userServiceClient;

    @InjectMocks
    private CompanyServiceImpl companyService;

    @Test
    void createCompany_defaultsStatusToPendingVerification() throws Exception {
        CompanyRequest req = CompanyRequest.builder()
                .name("Acme Corp")
                .companyStatus(CompanyStatus.ACTIVE)
                .build();

        when(userServiceClient.getActiveUserById(1L))
                .thenReturn(UserResponse.builder().id(1L).userStatus(UserStatus.ACTIVE).userRole(UserRole.ROLE_EMPLOYER).build());
        when(companyRepository.existsByOwnerId(1L)).thenReturn(false);
        when(companyRepository.existsByName("Acme Corp")).thenReturn(false);
        when(companyRepository.existsBySlug("acme-corp")).thenReturn(false);
        when(companyRepository.save(any(Company.class))).thenAnswer(inv -> inv.getArgument(0));

        CompanyResponse res = companyService.createCompany(1L, req);

        assertEquals(CompanyStatus.PENDING_VERIFICATION, res.getCompanyStatus());
    }

    @Test
    void updateCompany_rejectsNonOwner() {
        Company existing = Company.builder().id(10L).ownerId(1L).name("Acme Corp").build();
        CompanyRequest req = CompanyRequest.builder().name("Acme Corp").build();
        when(companyRepository.findById(10L)).thenReturn(Optional.of(existing));

        assertThrows(Exception.class, () -> companyService.updateCompany(99L, 10L, req));
    }

    @Test
    void updateCompany_updatesWebsiteAndAllowsKeepingRegistrationNumber() throws Exception {
        Company existing = Company.builder()
                .id(10L)
                .ownerId(1L)
                .name("Acme Corp")
                .website("https://old.example.com")
                .registrationNumber("REG-123")
                .build();
        CompanyRequest req = CompanyRequest.builder()
                .name("Acme Corp")
                .website("https://new.example.com")
                .registrationNumber("REG-123")
                .build();

        when(companyRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(companyRepository.save(any(Company.class))).thenAnswer(inv -> inv.getArgument(0));

        CompanyResponse res = companyService.updateCompany(1L, 10L, req);

        assertEquals("https://new.example.com", res.getWebsite());
    }

    @Test
    void verifyCompany_setsVerifiedAndActiveStatus() throws Exception {
        Company existing = Company.builder()
                .id(10L)
                .ownerId(1L)
                .name("Acme Corp")
                .companyStatus(CompanyStatus.PENDING_VERIFICATION)
                .build();
        when(companyRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(companyRepository.save(any(Company.class))).thenAnswer(inv -> inv.getArgument(0));

        CompanyResponse res = companyService.verifyCompany(10L);

        assertTrue(existing.isVerified());
        assertEquals(CompanyStatus.ACTIVE, res.getCompanyStatus());
    }
}
