package com.raj.user.service.clients;

import com.raj.user.service.entities.Hotel;
import com.raj.user.service.payload.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class HotelServiceClient {

    private final RestTemplate restTemplate;


    public Hotel getHotel(String hotelId, HttpEntity<Void> request) {

        ResponseEntity<ApiResponse<Hotel>> response =
                restTemplate.exchange(
                        "http://HOTELSERVICE/hotels/" + hotelId,
                        HttpMethod.GET,
                        request,
                        new ParameterizedTypeReference<ApiResponse<Hotel>>() {
                        }
                );

        return response.getBody().getData();
    }
}