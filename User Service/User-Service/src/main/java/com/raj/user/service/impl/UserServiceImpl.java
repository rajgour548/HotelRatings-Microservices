
package com.raj.user.service.impl;

import com.raj.user.service.clients.HotelServiceClient;
import com.raj.user.service.clients.RatingServiceClient;
import com.raj.user.service.entities.Hotel;
import com.raj.user.service.entities.Rating;
import com.raj.user.service.entities.User;
import com.raj.user.service.exceptions.ResourceNotFoundException;
import com.raj.user.service.repositories.UserRepository;
import com.raj.user.service.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RestTemplate restTemplate;
    private final RatingServiceClient ratingServiceClient;
    private final HotelServiceClient hotelServiceClient;

    // Extract the validated Auth0 JWT from Spring Security.
    private Jwt getCurrentJwt() {
        Object principal = SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        if (!(principal instanceof Jwt)) {
            throw new IllegalStateException("Authenticated JWT not found");
        }

        return (Jwt) principal;
    }

    // Create or update the local profile using trusted JWT claims.
    @Override
    public User syncCurrentUser() {

        Jwt jwt = getCurrentJwt();

        String auth0Subject = jwt.getSubject();

        if (auth0Subject == null || auth0Subject.isEmpty()) {
            throw new IllegalStateException("Auth0 subject is missing");
        }

        User user = userRepository.findByAuth0Subject(auth0Subject)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setUserId(UUID.randomUUID().toString());
                    newUser.setAuth0Subject(auth0Subject);
                    newUser.setEnabled(true);
                    return newUser;
                });

        String email = jwt.getClaimAsString("email");
        String name = jwt.getClaimAsString("name");

        // Also support custom claims added through an Auth0 Action.
        if (email == null) {
            email = jwt.getClaimAsString("https://hotel.com/email");
        }

        if (name == null) {
            name = jwt.getClaimAsString("https://hotel.com/name");
        }

        if (email != null) {
            user.setUserEmail(email);
        }

        if (name != null) {
            user.setUserName(name);
        }

        Object verified = jwt.getClaims().get("email_verified");

        if (verified == null) {
            verified = jwt.getClaims().get("https://hotel.com/email_verified");
        }

        if (verified instanceof Boolean) {
            user.setEmailVerified((Boolean) verified);
        }

        if (user.getUserEmail() == null || user.getUserEmail().isEmpty()) {
            throw new IllegalStateException(
                    "Email claim is missing. Configure email claims in your Auth0 Action."
            );
        }

        return userRepository.save(user);
    }

    // Read the currently authenticated user's local profile.
    @Override
    public User getCurrentUser() {

        String auth0Subject = getCurrentJwt().getSubject();

        return userRepository.findByAuth0Subject(auth0Subject)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User profile not found. Please synchronize your profile first."
                ));
    }

    @Override
    public List<User> getAllUser() {
        return userRepository.findAll();
    }

    // Fetch user, ratings and associated hotel information.
    @Override
    public User getUser(String userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + userId
                ));

        String token = getCurrentJwt().getTokenValue();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        Rating[] ratings = ratingServiceClient.getRatings(userId, request);

        if (ratings == null || ratings.length == 0) {
            user.setRatings(new ArrayList<>());
            return user;
        }

        List<Rating> ratingList = new ArrayList<>(Arrays.asList(ratings));

        for (Rating rating : ratingList) {

            if (rating == null || rating.getHotelId() == null) {
                continue;
            }
                Hotel hotel = hotelServiceClient.getHotel(
                        rating.getHotelId(),
                        request
                );

                rating.setHotel(hotel);
        }

        user.setRatings(ratingList);

        return user;
    }


    @Override
    public void deleteUser(String userId) {

        // First, verify that the user exists.
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + userId
                ));

        // Get the authenticated admin's JWT.
        Jwt jwt = getCurrentJwt();

        // Forward the same token to Rating Service.
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(jwt.getTokenValue());

        HttpEntity<Void> request = new HttpEntity<>(headers);

        // Delete all ratings belonging to this user.
        ratingServiceClient.deleteRatings(userId, request);

        // Delete the user only after rating cleanup succeeds.
        userRepository.delete(user);
    }

}
