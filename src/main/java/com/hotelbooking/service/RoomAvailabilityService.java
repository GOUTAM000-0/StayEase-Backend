
package com.hotelbooking.service;

import com.hotelbooking.dto.availability.RoomAvailabilityResponse;
import com.hotelbooking.entity.HotelStatus;
import com.hotelbooking.repository.BookingRepository;
import com.hotelbooking.repository.RoomRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class RoomAvailabilityService {

    private final RoomRepository rooms;
    private final BookingRepository bookings;

    public RoomAvailabilityService(
            RoomRepository rooms,
            BookingRepository bookings
    ) {
        this.rooms = rooms;
        this.bookings = bookings;
    }

    @Transactional(readOnly = true)
    public RoomAvailabilityResponse checkAvailability(
            Long roomId,
            LocalDate checkIn,
            LocalDate checkOut,
            Integer requestedRooms
    ) {

        // Validate dates
        if (checkIn == null || checkOut == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Check-in and check-out dates are required"
            );
        }

        if (checkIn.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Check-in date cannot be in the past"
            );
        }

        if (!checkOut.isAfter(checkIn)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Check-out date must be after check-in date"
            );
        }

        // Validate requested room count
        if (requestedRooms == null || requestedRooms <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Requested rooms must be greater than zero"
            );
        }

        // Find room and verify hotel approval
        var room = rooms.findById(roomId)
                .filter(r -> r.getHotel().getStatus() == HotelStatus.APPROVED)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Room not found"
                ));

        // Calculate total nights
        long totalNights = ChronoUnit.DAYS.between(checkIn, checkOut);

        // Find already booked rooms for overlapping dates
        Long bookedRooms = bookings.getBookedRooms(
                roomId,
                checkIn,
                checkOut,
                LocalDateTime.now()
        );

        // Calculate remaining inventory
        int availableRooms = Math.max(
                0,
                room.getTotalRooms() - bookedRooms.intValue()
        );

        // Calculate total price
        BigDecimal totalPrice = room.getPricePerNight()
                .multiply(BigDecimal.valueOf(totalNights))
                .multiply(BigDecimal.valueOf(requestedRooms));

        boolean available = availableRooms >= requestedRooms;

        return new RoomAvailabilityResponse(
                room.getId(),
                room.getRoomType(),
                checkIn,
                checkOut,
                totalNights,
                requestedRooms,
                availableRooms,
                room.getPricePerNight(),
                totalPrice,
                available
        );
    }
}
