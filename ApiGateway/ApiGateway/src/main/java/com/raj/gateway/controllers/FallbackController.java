
package com.raj.gateway.controllers;

import com.raj.gateway.payload.ApiResponse;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FallbackController {

    @RequestMapping(
            value = "/userFallback",
            method = {
                    RequestMethod.GET,
                    RequestMethod.POST,
                    RequestMethod.PUT,
                    RequestMethod.DELETE,
                    RequestMethod.PATCH
            }
    )
    public ResponseEntity<ApiResponse> userFallback() {
        return createFallbackResponse("User Service");
    }

    @RequestMapping(
            value = "/hotelFallback",
            method = {
                    RequestMethod.GET,
                    RequestMethod.POST,
                    RequestMethod.PUT,
                    RequestMethod.DELETE,
                    RequestMethod.PATCH
            }
    )
    public ResponseEntity<ApiResponse> hotelFallback() {
        return createFallbackResponse("Hotel Service");
    }

    @RequestMapping(
            value = "/ratingFallback",
            method = {
                    RequestMethod.GET,
                    RequestMethod.POST,
                    RequestMethod.PUT,
                    RequestMethod.DELETE,
                    RequestMethod.PATCH
            }
    )
    public ResponseEntity<ApiResponse> ratingFallback() {
        return createFallbackResponse("Rating Service");
    }

    private ResponseEntity<ApiResponse> createFallbackResponse(String serviceName) {

        ApiResponse response = ApiResponse.builder()
                .message(serviceName + " is currently unavailable. Please try again later.")
                .success(false)
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .build();

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(response);
    }
}
