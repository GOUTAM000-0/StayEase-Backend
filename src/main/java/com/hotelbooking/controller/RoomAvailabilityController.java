
package com.hotelbooking.controller;

import com.hotelbooking.dto.availability.RoomAvailabilityResponse;
import com.hotelbooking.service.RoomAvailabilityService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/rooms")
public class RoomAvailabilityController {

    private final RoomAvailabilityService availabilityService;

    public RoomAvailabilityController(
            RoomAvailabilityService availabilityService
    ) {
        this.availabilityService = availabilityService;
    }

    @GetMapping("/{roomId}/availability")
    public RoomAvailabilityResponse checkAvailability(
            @PathVariable Long roomId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate checkIn,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate checkOut,

            @RequestParam(defaultValue = "1")
            Integer requestedRooms
    ) {
        return availabilityService.checkAvailability(
                roomId,
                checkIn,
                checkOut,
                requestedRooms
        );
    }
}
