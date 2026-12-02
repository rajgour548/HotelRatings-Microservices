package com.raj.rating.clients;

import com.raj.rating.dto.UserProfileResponse;
import com.raj.rating.exceptions.ServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class UserServiceClient {

    private final RestTemplate restTemplate;

    @Retry(name = "userServiceRetry")
    @CircuitBreaker(
            name = "userServiceBreaker",
            fallbackMethod = "userFallback"
    )
    public UserProfileResponse getCurrentUser(HttpEntity<Void> request) {

        ResponseEntity<UserProfileResponse> response =
                restTemplate.exchange(
                        "http://USER-SERVICE/users/me",
                        HttpMethod.GET,
                        request,
                        UserProfileResponse.class
                );

        return response.getBody();
    }

    public UserProfileResponse userFallback(
            HttpEntity<Void> request,
            Throwable exception) {

        // Preserve authentication and other client-side errors.
        if (exception instanceof HttpClientErrorException) {
            throw (HttpClientErrorException) exception;
        }

        throw new ServiceUnavailableException(
                "User service is temporarily unavailable",
                exception
        );
    }
}