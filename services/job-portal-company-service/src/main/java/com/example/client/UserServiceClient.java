package com.example.client;

import com.example.domain.UserStatus;
import com.example.dto.response.UserResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class UserServiceClient {

    private final RestClient restClient;

    public UserServiceClient(
            RestClient.Builder loadBalancedRestClientBuilder,
            @Value("${services.user-service.url:http://job-portal-user-service}") String userServiceUrl
    ) {
        this.restClient = loadBalancedRestClientBuilder
                .baseUrl(userServiceUrl)
                .build();
    }

    public UserResponse getActiveUserById(Long userId) {
        try {
            // Internal service-to-service call: include requester headers so user-service
            // authorization allows the lookup (same-user check) when called outside the gateway.
            UserResponse user = restClient.get()
                    .uri("/api/user/{userId}", userId)
                    .header("X-User-Id", String.valueOf(userId))
                    .retrieve()
                    .body(UserResponse.class);
            if (user == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
            }
            if (user.getUserStatus() != null && user.getUserStatus() != UserStatus.ACTIVE) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "User account is " + user.getUserStatus().name().toLowerCase());
            }
            return user;
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "User service is unavailable: " + e.getMessage());
        }
    }
}
