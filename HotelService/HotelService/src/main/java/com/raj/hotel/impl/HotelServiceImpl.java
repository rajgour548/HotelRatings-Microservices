
package com.raj.hotel.impl;

import com.raj.hotel.clients.RatingServiceClient;
import com.raj.hotel.entities.Hotel;
import com.raj.hotel.exceptions.ResourceNotFoundException;
import com.raj.hotel.repositories.HotelRepository;
import com.raj.hotel.services.HotelService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.UUID;

@Service
public class HotelServiceImpl implements HotelService {

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private RatingServiceClient ratingServiceClient;

    @Override
    public Hotel createHotel(Hotel hotel) {
        String randomHotelId = UUID.randomUUID().toString();
        hotel.setHotelId(randomHotelId);
        return hotelRepository.save(hotel);
    }

    @Override
    public List<Hotel> getAllHotels() {
        return hotelRepository.findAll();
    }

    @Override
    public Hotel getHotelById(String hotelId) {
        return hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Hotel with given id is not found !! " + hotelId
                ));
    }

    @Override
    public Hotel updateHotel(String hotelId, Hotel hotel) {
        Hotel existingHotel = getHotelById(hotelId);
        existingHotel.setHotelName(hotel.getHotelName());
        existingHotel.setHotelAbout(hotel.getHotelAbout());
        existingHotel.setHotelLocation(hotel.getHotelLocation());

        return hotelRepository.save(existingHotel);
    }

    @Override
    public void deleteHotel(String hotelId) {

        // First, verify that the hotel exists.
        Hotel existingHotel = getHotelById(hotelId);

        // Get the authenticated admin's JWT.
        Object principal = SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        if (!(principal instanceof Jwt)) {
            throw new IllegalStateException("Authenticated JWT not found");
        }

        Jwt jwt = (Jwt) principal;

        // Forward the same token to Rating Service.
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(jwt.getTokenValue());

        HttpEntity<Void> request = new HttpEntity<>(headers);

        // Delete all ratings belonging to this hotel.
        ratingServiceClient.deleteRatings(hotelId, request);

        // Delete the hotel only after rating cleanup succeeds.
        hotelRepository.delete(existingHotel);
    }
}
