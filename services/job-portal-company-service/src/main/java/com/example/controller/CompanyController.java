package com.example.controller;

import com.example.domain.CompanyStatus;
import com.example.domain.CompanyType;
import com.example.domain.IndustryType;
import com.example.dto.request.CompanyRequest;
import com.example.dto.response.ApiResponse;
import com.example.dto.response.CompanyResponse;
import com.example.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Arrays;
import java.util.List;



@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {
    private final CompanyService companyService;

    @PostMapping
    public ResponseEntity<CompanyResponse> createCompany(
            @RequestHeader("X-User-Id") Long ownerId,
            @RequestBody @Valid CompanyRequest req
            ) throws Exception {

       return ResponseEntity.status(HttpStatus.CREATED)
                .body(companyService.createCompany(ownerId,req));
    }


    @GetMapping("/{id}")
    public ResponseEntity<CompanyResponse> getCompanyById(
            @PathVariable("id") Long id
    ) throws Exception {

        return ResponseEntity.ok(companyService.getCompanyById(id));
    }

    @GetMapping("/my")
    public ResponseEntity<CompanyResponse> getMyCompany(
            @RequestHeader("X-User-Id") Long ownerId
    ) throws Exception{
        return ResponseEntity.ok(companyService.getMyCompany(ownerId));
    }

    @GetMapping
    public ResponseEntity<Page<CompanyResponse>> getAllCompanies(
            @RequestParam(required = false) CompanyType companyType,
            @RequestParam(required = false) CompanyStatus companyStatus,
            @RequestParam(required = false) IndustryType industryType,
            @RequestHeader(value = "X-User-Role", required = false) String roles,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
            ){
        int safeSize = Math.min(Math.max(size, 1), 100);
        boolean isAdmin = roles != null && Arrays.stream(roles.split(","))
                .map(String::trim)
                .anyMatch("ROLE_ADMIN"::equals);
        // Public listings should only expose active companies. Admins may filter explicitly.
        CompanyStatus effectiveStatus = isAdmin ? companyStatus : CompanyStatus.ACTIVE;
        return ResponseEntity.ok(
                companyService.getAllCompanies(companyType, effectiveStatus, industryType, PageRequest.of(Math.max(page, 0), safeSize))
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<CompanyResponse> updateCompany(
            @PathVariable("id") Long companyId,
            @RequestHeader("X-User-Id") Long ownerId,
            @RequestBody @Valid CompanyRequest req
    ) throws Exception{
        return ResponseEntity
                .ok(companyService.updateCompany(ownerId,companyId,req));
    }

    @PatchMapping("/{id}/verify")
    public ResponseEntity<CompanyResponse> verifyCompany(
            @PathVariable("id") Long companyId,
            @RequestHeader(value = "X-User-Role", required = false) String roles
    ) throws Exception{
        requireAdmin(roles);
        return ResponseEntity
                .ok(companyService.verifyCompany(companyId));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<CompanyResponse> deactivate(
            @PathVariable("id") Long companyId,
            @RequestHeader(value = "X-User-Role", required = false) String roles
    ) throws Exception{
        requireAdmin(roles);
        return ResponseEntity
                .ok(companyService.deactivateCompany(companyId));
    }

    private void requireAdmin(String roles) {
        boolean isAdmin = roles != null && Arrays.stream(roles.split(","))
                .map(String::trim)
                .anyMatch("ROLE_ADMIN"::equals);
        if (!isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteCompany(
            @PathVariable("id") Long companyId,
            @RequestHeader("X-User-Id") Long ownerId
    ) throws Exception {
        companyService.deleteCompany(companyId,ownerId);
        return ResponseEntity.ok(
                new ApiResponse("Company Deleted Successfully",
                        true));
    }


}
