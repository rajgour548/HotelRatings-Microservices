package com.raj.user.service.clients;

import com.raj.user.service.entities.Rating;
import com.raj.user.service.exceptions.ServiceUnavailableException;
import com.raj.user.service.payload.ApiResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
@RequiredArgsConstructor
public class RatingServiceClient {

    private final RestTemplate restTemplate;

    @Retry(name = "ratingHotelService")
    @CircuitBreaker(
            name = "ratingHotelBreaker",
            fallbackMethod = "ratingsFallback"
    )
    public Rating[] getRatings(String userId, HttpEntity<Void> request) {

        ResponseEntity<ApiResponse<Rating[]>> response = restTemplate.exchange(
                "http://RATINGSERVICE/ratings/users/" + userId,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<ApiResponse<Rating[]>>() {}
        );

        return response.getBody().getData();
    }

    public Rating[] ratingsFallback(
            String userId,
            HttpEntity<Void> request,
            Throwable exception) {

        log.error("Rating service call failed for userId: {}", userId, exception);

        if (exception instanceof HttpStatusCodeException) {
            throw (HttpStatusCodeException) exception;
        }

        throw new ServiceUnavailableException(
                "Rating service is temporarily unavailable",
                exception
        );
    }
    public void deleteRatings(String userId, HttpEntity<Void> request) {

        restTemplate.exchange(
                "http://RATINGSERVICE/ratings/users/" + userId,
                HttpMethod.DELETE,
                request,
                Void.class
        );
    }
}