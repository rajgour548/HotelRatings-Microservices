
package com.raj.rating.impl;

import com.raj.rating.dto.CreateRatingRequest;
import com.raj.rating.dto.UserProfileResponse;
import com.raj.rating.entities.Rating;
import com.raj.rating.repositories.RatingRepository;
import com.raj.rating.services.RatingService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RatingServiceImpl implements RatingService {

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private com.raj.rating.clients.UserServiceClient userServiceClient;

    @Autowired
    private com.raj.rating.clients.HotelServiceClient hotelServiceClient;

    @Override
    public Rating createRatings(CreateRatingRequest request) {

        // Get the authenticated user's JWT
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !(authentication.getPrincipal() instanceof Jwt)) {
            throw new IllegalStateException("Authenticated JWT not found");
        }

        Jwt jwt = (Jwt) authentication.getPrincipal();

        // Forward the same access token to User Service
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(jwt.getTokenValue());

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        UserProfileResponse user =
                userServiceClient.getCurrentUser(entity);

        if (user == null || user.getData() == null ||
                user.getData().getUserId() == null) {
            throw new IllegalStateException("User profile not found");
        }
        // Verify that the requested hotel exists
        hotelServiceClient.getHotel(
                request.getHotelId(),
                entity
        );

        // Build Rating using server-controlled userId
        Rating rating = new Rating();
        rating.setUserId(user.getData().getUserId());
        rating.setHotelId(request.getHotelId());
        rating.setRating(request.getRating());
        rating.setFeedback(request.getFeedback());

        return ratingRepository.save(rating);
    }

    @Override
    public List<Rating> getAllRatings() {
        return ratingRepository.findAll();
    }

    @Override
    public List<Rating> getRatingByUserId(String userId) {
        return ratingRepository.findByUserId(userId);
    }
    @Override
    public List<Rating> getRatingByHotelId(String hotelId) {
        return ratingRepository.findByHotelId(hotelId);
    }

    @Override
    public void deleteRatingsByUserId(String userId) {
        ratingRepository.deleteByUserId(userId);
    }

    @Override
    public void deleteRatingsByHotelId(String hotelId) {
        ratingRepository.deleteByHotelId(hotelId);
    }

}
