
package com.hotelbooking.controller;

import com.hotelbooking.dto.Dtos.HotelView;
import com.hotelbooking.dto.hotel.HotelDetailsResponse;
import com.hotelbooking.entity.HotelStatus;
import com.hotelbooking.repository.HotelRepository;
import com.hotelbooking.dto.room.RoomResponse;
import com.hotelbooking.repository.RoomRepository;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/hotels")
public class HotelSearchController {

    private final HotelRepository hotels;
    private final RoomRepository rooms;

    public HotelSearchController(HotelRepository hotels, RoomRepository rooms) {
        this.hotels = hotels;
        this.rooms = rooms;
    }

    // Search approved hotels by city
    @GetMapping("/search")
    public List<HotelView> searchHotels(@RequestParam String city) {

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

    // Get details of a single approved hotel
    @GetMapping("/{hotelId}")
    public HotelDetailsResponse getHotelDetails(
            @PathVariable Long hotelId) {

        var hotel = hotels.findByIdAndStatus(
                hotelId,
                HotelStatus.APPROVED
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Hotel not found"
        ));

        return HotelDetailsResponse.of(hotel);
    }

    // Get rooms of an approved hotel
    @GetMapping("/{hotelId}/rooms")
    public List<RoomResponse> getHotelRooms(
            @PathVariable Long hotelId
    ) {

        hotels.findByIdAndStatus(
                hotelId,
                HotelStatus.APPROVED
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Hotel not found"
        ));

        return rooms.findByHotel_IdAndHotel_Status(
                        hotelId,
                        HotelStatus.APPROVED
                ).stream()
                .map(RoomResponse::of)
                .toList();
    }
}
