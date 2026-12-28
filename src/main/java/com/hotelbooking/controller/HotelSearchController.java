
package com.hotelbooking.controller;

import com.hotelbooking.dto.Dtos.HotelView;
import com.hotelbooking.entity.HotelStatus;
import com.hotelbooking.repository.HotelRepository;

import java.util.List;

import org.springframework.web.bind.annotation.*;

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

        return hotels.findByStatusAndCityContainingIgnoreCase(
                        HotelStatus.APPROVED,
                        city.trim()
                ).stream()
                .map(HotelView::of)
                .toList();
    }
}
