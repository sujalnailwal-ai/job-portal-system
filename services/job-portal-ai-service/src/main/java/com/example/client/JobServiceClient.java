package com.example.client;

import com.example.domain.JobStatus;
import com.example.dto.response.JobResponse;
import com.example.exception.AiServiceException;
import com.example.payload.AiJobSearchFilters;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriBuilder;

import java.net.URI;
import java.util.Collections;
import java.util.List;

@Component
public class JobServiceClient {

    private record JobPageResponse(List<JobResponse> content) {}

    private final RestClient restClient;

    public JobServiceClient(
            RestClient.Builder loadBalancedRestClientBuilder,
            @Value("${services.job-service.url:http://job-portal-job-service}") String jobServiceUrl
    ) {
        this.restClient = loadBalancedRestClientBuilder
                .baseUrl(jobServiceUrl)
                .build();
    }

    public List<JobResponse> searchJobs(AiJobSearchFilters filters) {
        try {
            JobPageResponse page = restClient.get()
                    .uri(uriBuilder -> buildSearchUri(uriBuilder, filters))
                    .retrieve()
                    .body(JobPageResponse.class);
            return page != null && page.content() != null ? page.content() : Collections.emptyList();
        } catch (RestClientException e) {
            throw new AiServiceException("Failed to fetch jobs from job-service: " + e.getMessage(), e);
        }
    }

    public List<JobResponse> getOpenJobs() {
        return searchJobs(AiJobSearchFilters.builder().build());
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
            throw new AiServiceException("Failed to fetch job from job-service: " + e.getMessage(), e);
        }
    }

    private URI buildSearchUri(UriBuilder uriBuilder, AiJobSearchFilters filters) {
        UriBuilder builder = uriBuilder.path("/api/jobs")
                .queryParam("jobStatus", JobStatus.OPEN.name())
                .queryParam("page", 0)
                .queryParam("size", 25);
        if (filters != null) {
            if (isPresent(filters.getKeyword())) {
                builder.queryParam("keyword", filters.getKeyword().trim());
            }
            if (isPresent(filters.getLocation())) {
                builder.queryParam("location", filters.getLocation().trim());
            }
            if (filters.getMinSalary() != null) {
                builder.queryParam("minSalary", filters.getMinSalary());
            }
            if (filters.getMaxSalary() != null) {
                builder.queryParam("maxSalary", filters.getMaxSalary());
            }
            if (filters.getJobType() != null) {
                builder.queryParam("jobType", filters.getJobType().name());
            }
            if (filters.getWorkMode() != null) {
                builder.queryParam("workMode", filters.getWorkMode().name());
            }
            if (filters.getExperienceLevel() != null) {
                builder.queryParam("experienceLevel", filters.getExperienceLevel().name());
            }
        }
        return builder.build();
    }

    private boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }
}
