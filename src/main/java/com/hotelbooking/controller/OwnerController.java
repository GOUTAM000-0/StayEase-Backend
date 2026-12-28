
package com.hotelbooking.controller;

import com.hotelbooking.dto.Dtos.HotelRegistration;
import com.hotelbooking.dto.Dtos.OwnerHotelView;
import com.hotelbooking.entity.Hotel;
import com.hotelbooking.entity.User;
import com.hotelbooking.repository.HotelRepository;
import com.hotelbooking.repository.UserRepository;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/owner")
public class OwnerController {

    private final HotelRepository hotels;
    private final UserRepository users;

    public OwnerController(HotelRepository hotels, UserRepository users) {
        this.hotels = hotels;
        this.users = users;
    }

    // Submit a new hotel for admin approval
    @PostMapping("/hotels")
    @ResponseStatus(HttpStatus.CREATED)
    public OwnerHotelView registerHotel(
            @Valid @RequestBody HotelRegistration in,
            @AuthenticationPrincipal Jwt jwt) {

        User owner = users.findByEmail(jwt.getSubject())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Owner account not found"));

        Hotel hotel = new Hotel();
        hotel.setOwner(owner);
        hotel.setName(in.name().trim());
        hotel.setRegNo(in.regNo().trim());
        hotel.setCity(in.city().trim());
        hotel.setAddress(in.address().trim());
        hotel.setCheckInTime(in.checkInTime());
        hotel.setCheckOutTime(in.checkOutTime());

        // New hotel applications always start as PENDING
        hotel.setStatus(com.hotelbooking.entity.HotelStatus.PENDING);

        return OwnerHotelView.of(hotels.save(hotel));
    }

    // View hotels submitted by the logged-in owner
    @GetMapping("/hotels")
    public List<OwnerHotelView> getMyHotels(
            @AuthenticationPrincipal Jwt jwt) {

        return hotels.findByOwnerEmail(jwt.getSubject())
                .stream()
                .map(OwnerHotelView::of)
                .toList();
    }
}
