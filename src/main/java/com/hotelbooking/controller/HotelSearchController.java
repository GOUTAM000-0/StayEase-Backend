
package com.hotelbooking.controller;

import com.hotelbooking.dto.Dtos.HotelView;
import com.hotelbooking.entity.HotelStatus;
import com.hotelbooking.repository.HotelRepository;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/hotels")
public class HotelSearchController {

    private final HotelRepository hotels;

    public HotelSearchController(HotelRepository hotels) {
        this.hotels = hotels;
    }

    @GetMapping("/search")
    public List<HotelView> searchHotels(
            @RequestParam String city) {

        if (city == null || city.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "City name cannot be empty"
            );
        }

        return hotels.findByStatusAndCityContainingIgnoreCase(
                        HotelStatus.APPROVED,
                        city.trim()
                ).stream()
                .map(HotelView::of)
                .toList();
    }
}
