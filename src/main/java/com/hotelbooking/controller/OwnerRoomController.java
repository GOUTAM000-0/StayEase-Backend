
package com.hotelbooking.controller;

import com.hotelbooking.dto.Dtos.RoomRegistration;
import com.hotelbooking.dto.Dtos.RoomView;
import com.hotelbooking.entity.Hotel;
import com.hotelbooking.entity.HotelStatus;
import com.hotelbooking.entity.Room;
import com.hotelbooking.repository.HotelRepository;
import com.hotelbooking.repository.RoomRepository;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/owner/hotels/{hotelId}/rooms")
public class OwnerRoomController {

    private final HotelRepository hotels;
    private final RoomRepository rooms;

    public OwnerRoomController(
            HotelRepository hotels,
            RoomRepository rooms) {
        this.hotels = hotels;
        this.rooms = rooms;
    }

    private Hotel getApprovedHotel(Long hotelId, String email) {

        Hotel hotel = hotels.findById(hotelId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Hotel not found"));

        if (!hotel.getOwner().getEmail().equals(email)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Hotel not found");
        }

        if (hotel.getStatus() != HotelStatus.APPROVED) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only approved hotels can manage rooms");
        }

        return hotel;
    }

    // Add a room category
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomView addRoom(
            @PathVariable Long hotelId,
            @Valid @RequestBody RoomRegistration in,
            @AuthenticationPrincipal Jwt jwt) {

        Hotel hotel = getApprovedHotel(hotelId, jwt.getSubject());

        Room room = new Room();
        room.setHotel(hotel);
        room.setRoomType(in.roomType().trim());
        room.setDescription(in.description());
        room.setPricePerNight(in.pricePerNight());
        room.setCapacity(in.capacity());
        room.setTotalRooms(in.totalRooms());

        return RoomView.of(rooms.save(room));
    }

    // View room categories of an approved hotel
    @GetMapping
    public List<RoomView> getRooms(
            @PathVariable Long hotelId,
            @AuthenticationPrincipal Jwt jwt) {

        getApprovedHotel(hotelId, jwt.getSubject());

        return rooms.findByHotelId(hotelId)
                .stream()
                .map(RoomView::of)
                .toList();
    }
}
