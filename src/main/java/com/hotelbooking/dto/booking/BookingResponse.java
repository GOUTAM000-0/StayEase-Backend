
package com.hotelbooking.dto.booking;

import com.hotelbooking.entity.Booking;
import com.hotelbooking.entity.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BookingResponse(
        Long bookingId,
        Long roomId,
        String roomType,
        String hotelName,
        LocalDate checkIn,
        LocalDate checkOut,
        Integer roomsBooked,
        BigDecimal totalAmount,
        BookingStatus status,
        LocalDateTime holdExpiresAt
) {

    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getRoom().getId(),
                booking.getRoom().getRoomType(),
                booking.getRoom().getHotel().getName(),
                booking.getCheckIn(),
                booking.getCheckOut(),
                booking.getRoomsBooked(),
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getHoldExpiresAt()
        );
    }
}
