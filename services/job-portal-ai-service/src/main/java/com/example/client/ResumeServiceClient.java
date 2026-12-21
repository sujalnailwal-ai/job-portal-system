package com.example.client;

import com.example.dto.response.ResumeResponse;
import com.example.exception.AiServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ResumeServiceClient {

    private final RestClient restClient;

    public ResumeServiceClient(
            RestClient.Builder loadBalancedRestClientBuilder,
            @Value("${services.resume-service.url:http://job-portal-resume-service}") String resumeServiceUrl
    ) {
        this.restClient = loadBalancedRestClientBuilder
                .baseUrl(resumeServiceUrl)
                .build();
    }

    public ResumeResponse getResumeById(Long resumeId, Long candidateId) {
        try {
            ResumeResponse resume = restClient.get()
                    .uri("/api/resume/{id}", resumeId)
                    .header("X-User-Id", String.valueOf(candidateId))
                    .retrieve()
                    .body(ResumeResponse.class);
            if (resume == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume not found");
            }
            return resume;
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume not found");
        } catch (RestClientException e) {
            throw new AiServiceException("Failed to fetch resume from resume-service: " + e.getMessage(), e);
        }
    }
}
