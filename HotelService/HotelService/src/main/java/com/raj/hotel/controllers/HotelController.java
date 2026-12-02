
package com.raj.hotel.controllers;

import com.raj.hotel.entities.Hotel;
import com.raj.hotel.payload.ApiResponse;
import com.raj.hotel.services.HotelService;

import jakarta.servlet.http.HttpServletRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/hotels")
@RequiredArgsConstructor
public class HotelController {

    private final HotelService hotelService;

    @PostMapping
    public ResponseEntity<ApiResponse<Hotel>> createHotel(
           @Valid @RequestBody Hotel hotel,
            HttpServletRequest request) {

        Hotel savedHotel = hotelService.createHotel(hotel);

        return successResponse(
                savedHotel,
                HttpStatus.CREATED,
                "Hotel created successfully",
                request.getRequestURI()
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Hotel>>> getAllHotel(
            HttpServletRequest request) {

        List<Hotel> hotels = hotelService.getAllHotels();

        return successResponse(
                hotels,
                HttpStatus.OK,
                "Hotels fetched successfully",
                request.getRequestURI()
        );
    }

    @GetMapping("/{hotelId}")
    public ResponseEntity<ApiResponse<Hotel>> getHotelById(
            @PathVariable String hotelId,
            HttpServletRequest request) {

        Hotel hotel = hotelService.getHotelById(hotelId);

        return successResponse(
                hotel,
                HttpStatus.OK,
                "Hotel fetched successfully",
                request.getRequestURI()
        );
    }

    @PutMapping("/{hotelId}")
    public ResponseEntity<ApiResponse<Hotel>> updateHotel(
            @PathVariable String hotelId,
            @Valid @RequestBody Hotel hotel,
            HttpServletRequest request) {

        Hotel updatedHotel = hotelService.updateHotel(hotelId, hotel);

        return successResponse(
                updatedHotel,
                HttpStatus.OK,
                "Hotel updated successfully",
                request.getRequestURI()
        );
    }

    @DeleteMapping("/{hotelId}")
    public ResponseEntity<Void> deleteHotel(
            @PathVariable String hotelId) {

        hotelService.deleteHotel(hotelId);

        return ResponseEntity.noContent().build();
    }

    // Common success response builder
    private <T> ResponseEntity<ApiResponse<T>> successResponse(
            T data,
            HttpStatus status,
            String message,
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
