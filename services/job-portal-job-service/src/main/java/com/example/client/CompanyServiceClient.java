package com.example.client;

import com.example.dto.response.CompanyResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Component
public class CompanyServiceClient {

    private final RestClient restClient;

    public CompanyServiceClient(
            RestClient.Builder loadBalancedRestClientBuilder,
            @Value("${services.company-service.url:http://job-portal-company-service}") String companyServiceUrl
    ) {
        this.restClient = loadBalancedRestClientBuilder
                .baseUrl(companyServiceUrl)
                .build();
    }

    public CompanyResponse getMyCompany(Long ownerId) {
        try {
            CompanyResponse company = restClient.get()
                    .uri("/api/companies/my")
                    .header("X-User-Id", String.valueOf(ownerId))
                    .retrieve()
                    .body(CompanyResponse.class);
            if (company == null || company.getId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Employer must register a company before posting a job");
            }
            return company;
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Employer must register a company before posting a job");
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Company service is unavailable: " + e.getMessage());
        }
    }

    public CompanyResponse getCompanyByIdOrStub(Long companyId) {
        if (companyId == null) {
            return null;
        }
        try {
            CompanyResponse company = restClient.get()
                    .uri("/api/companies/{id}", companyId)
                    .retrieve()
                    .body(CompanyResponse.class);
            return company != null ? company : CompanyResponse.builder().id(companyId).build();
        } catch (RestClientException e) {
            log.warn("Could not enrich company {} from company-service: {}", companyId, e.getMessage());
            return CompanyResponse.builder().id(companyId).build();
        }
    }
}
