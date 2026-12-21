package com.example.client;

import com.example.dto.response.CompanyResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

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

    public CompanyResponse getCompanyById(Long companyId) {
        try {
            CompanyResponse company = restClient.get()
                    .uri("/api/companies/{id}", companyId)
                    .retrieve()
                    .body(CompanyResponse.class);
            if (company == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Company not found");
            }
            return company;
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Company not found");
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Company service is unavailable: " + e.getMessage());
        }
    }
}
