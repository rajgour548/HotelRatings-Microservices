
package com.raj.rating.clients;

import com.raj.rating.entities.Hotel;
import com.raj.rating.payload.ApiResponse;
import com.raj.rating.exceptions.ServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class HotelServiceClient {

    private final RestTemplate restTemplate;

    @Retry(name = "hotelServiceRetry")
    @CircuitBreaker(
            name = "hotelServiceBreaker",
            fallbackMethod = "hotelFallback"
    )
    public Hotel getHotel(String hotelId, HttpEntity<Void> request) {

        ResponseEntity<ApiResponse<Hotel>> response =
                restTemplate.exchange(
                        "http://HOTELSERVICE/hotels/" + hotelId,
                        HttpMethod.GET,
                        request,
                        new ParameterizedTypeReference<ApiResponse<Hotel>>() {}
                );

        return response.getBody().getData();
    }

    public Hotel hotelFallback(
            String hotelId,
            HttpEntity<Void> request,
            Throwable exception) {

        if (exception instanceof HttpClientErrorException) {
            throw (HttpClientErrorException) exception;
        }

        throw new ServiceUnavailableException(
                "Hotel service is temporarily unavailable",
                exception
        );
    }
}
