package com.raj.hotel.clients;

import com.raj.hotel.exceptions.ServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class RatingServiceClient {

    private final RestTemplate restTemplate;

    @CircuitBreaker(
            name = "ratingServiceBreaker",
            fallbackMethod = "deleteRatingsFallback"
    )
    public void deleteRatings(String hotelId, HttpEntity<Void> request) {

        restTemplate.exchange(
                "http://RATINGSERVICE/ratings/hotels/" + hotelId,
                HttpMethod.DELETE,
                request,
                Void.class
        );
    }

    public void deleteRatingsFallback(
            String hotelId,
            HttpEntity<Void> request,
            Throwable exception) {

        // Preserve downstream 4xx responses such as 401, 403 and 404.
        if (exception instanceof HttpClientErrorException) {
            throw (HttpClientErrorException) exception;
        }

        throw new ServiceUnavailableException(
                "Rating service is temporarily unavailable",
                exception
        );
    }
}