
package com.raj.user.service.controllers;

import com.raj.user.service.entities.User;
import com.raj.user.service.exceptions.ResourceNotFoundException;
import com.raj.user.service.payload.ApiResponse;
import com.raj.user.service.services.UserService;


import io.github.resilience4j.ratelimiter.annotation.RateLimiter;

import jakarta.servlet.http.HttpServletRequest;

import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    private final Logger logger =
            LoggerFactory.getLogger(UserController.class);

    // Create or synchronize authenticated user's profile
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<User>> syncCurrentUser(
            HttpServletRequest request) {

        User user = userService.syncCurrentUser();

        return successResponse(
                user,
                HttpStatus.OK,
                "User profile synchronized successfully",
                request.getRequestURI()
        );
    }

    // Get authenticated user's local profile
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<User>> getCurrentUser(
            HttpServletRequest request) {

        User user = userService.getCurrentUser();

        return successResponse(
                user,
                HttpStatus.OK,
                "User profile fetched successfully",
                request.getRequestURI()
        );
    }

    // Get user with ratings and hotel information
    @GetMapping("/{userId}")
    @RateLimiter(
            name = "ratingHotelRateLimiter",
            fallbackMethod = "ratingHotelFallback"
    )
    public ResponseEntity<ApiResponse<User>> getUserById(
            @PathVariable String userId,
            HttpServletRequest request) {

        logger.info("Fetching user: {}", userId);

        User user = userService.getUser(userId);

        return successResponse(
                user,
                HttpStatus.OK,
                "User fetched successfully",
                request.getRequestURI()
        );
    }

    // Fallback when downstream services are unavailable
    public ResponseEntity<ApiResponse<User>> ratingHotelFallback(
            String userId,
            HttpServletRequest request,
            Throwable ex) {

        // Do not convert business-level 404 errors into 503 errors.
        if (ex instanceof ResourceNotFoundException) {
            throw (ResourceNotFoundException) ex;
        }

        logger.error(
                "Unable to fetch user details for {}: {}",
                userId,
                ex.getMessage()
        );

        ApiResponse<User> response = ApiResponse.<User>builder()
                .timestamp(Instant.now())
                .status(HttpStatus.SERVICE_UNAVAILABLE.value())
                .success(false)
                .message("User details are temporarily unavailable")
                .data(null)
                .path(request.getRequestURI())
                .errors(null)
                .build();

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(response);
    }

    // Get all users
    @GetMapping
    public ResponseEntity<ApiResponse<List<User>>> getAllUser(
            HttpServletRequest request) {

        List<User> users = userService.getAllUser();

        return successResponse(
                users,
                HttpStatus.OK,
                "Users fetched successfully",
                request.getRequestURI()
        );
    }

    // Delete user
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable String userId) {

        userService.deleteUser(userId);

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
