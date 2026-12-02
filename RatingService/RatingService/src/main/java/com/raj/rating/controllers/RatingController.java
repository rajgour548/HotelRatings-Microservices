
package com.raj.rating.controllers;

import com.raj.rating.dto.CreateRatingRequest;
import com.raj.rating.entities.Rating;
import com.raj.rating.payload.ApiResponse;
import com.raj.rating.services.RatingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/ratings")
public class RatingController {

    @Autowired
    private RatingService ratingService;

    @PostMapping
    public ResponseEntity<ApiResponse<Rating>> create(
            @Valid @RequestBody CreateRatingRequest request,
            HttpServletRequest httpRequest) {

        Rating rating = ratingService.createRatings(request);

        return successResponse(
                rating,
                "Rating created successfully",
                HttpStatus.CREATED,
                httpRequest.getRequestURI()
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Rating>>> getAllRatings(
            HttpServletRequest httpRequest) {

        return successResponse(
                ratingService.getAllRatings(),
                "Ratings fetched successfully",
                HttpStatus.OK,
                httpRequest.getRequestURI()
        );
    }

    @GetMapping("/hotels/{hotelId}")
    public ResponseEntity<ApiResponse<List<Rating>>> getRatingsByHotelId(
            @PathVariable String hotelId,
            HttpServletRequest httpRequest) {

        return successResponse(
                ratingService.getRatingByHotelId(hotelId),
                "Hotel ratings fetched successfully",
                HttpStatus.OK,
                httpRequest.getRequestURI()
        );
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<List<Rating>>> getRatingsByUserId(
            @PathVariable String userId,
            HttpServletRequest httpRequest) {

        return successResponse(
                ratingService.getRatingByUserId(userId),
                "User ratings fetched successfully",
                HttpStatus.OK,
                httpRequest.getRequestURI()
        );
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<Void> deleteRatingsByUserId(
            @PathVariable String userId) {

        ratingService.deleteRatingsByUserId(userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/hotels/{hotelId}")
    public ResponseEntity<Void> deleteRatingsByHotelId(
            @PathVariable String hotelId) {

        ratingService.deleteRatingsByHotelId(hotelId);
        return ResponseEntity.noContent().build();
    }

    private <T> ResponseEntity<ApiResponse<T>> successResponse(
            T data,
            String message,
            HttpStatus status,
            String path) {

        ApiResponse<T> response = ApiResponse.<T>builder()
                .timestamp(Instant.now())
                .status(status.value())
                .success(true)
                .message(message)
                .data(data)
                .path(path)
                .errors(null)
                .build();

        return ResponseEntity.status(status).body(response);
    }
}
