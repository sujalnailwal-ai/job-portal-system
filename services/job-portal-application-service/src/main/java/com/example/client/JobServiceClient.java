package com.example.client;

import com.example.dto.response.JobResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class JobServiceClient {

    private final RestClient restClient;

    public JobServiceClient(
            RestClient.Builder loadBalancedRestClientBuilder,
            @Value("${services.job-service.url:http://job-portal-job-service}") String jobServiceUrl
    ) {
        this.restClient = loadBalancedRestClientBuilder
                .baseUrl(jobServiceUrl)
                .build();
    }

    public JobResponse getJobById(Long jobId) {
        try {
            JobResponse job = restClient.get()
                    .uri("/api/jobs/{id}", jobId)
                    .retrieve()
                    .body(JobResponse.class);
            if (job == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found");
            }
            return job;
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found");
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Job service is unavailable: " + e.getMessage());
        }
    }
}
