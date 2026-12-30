
package com.hotelbooking.dto.availability;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RoomAvailabilityResponse(
        Long roomId,
        String roomType,
        LocalDate checkIn,
        LocalDate checkOut,
        long totalNights,
        Integer requestedRooms,
        Integer availableRooms,
        BigDecimal pricePerNight,
        BigDecimal totalPrice,
        boolean available
) {}
