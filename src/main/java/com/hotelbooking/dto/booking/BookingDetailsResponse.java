
package com.hotelbooking.dto.booking;

import com.hotelbooking.entity.Booking;
import com.hotelbooking.entity.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BookingDetailsResponse(

        Long bookingId,
        Long roomId,
        String roomType,
        String hotelName,
        String hotelCity,
        LocalDate checkIn,
        LocalDate checkOut,
        Integer roomsBooked,
        BigDecimal totalAmount,
        BookingStatus status,
        LocalDateTime createdAt,
        LocalDateTime holdExpiresAt

) {

    public static BookingDetailsResponse from(Booking booking) {

        return new BookingDetailsResponse(
                booking.getId(),
                booking.getRoom().getId(),
                booking.getRoom().getRoomType(),
                booking.getRoom().getHotel().getName(),
                booking.getRoom().getHotel().getCity(),
                booking.getCheckIn(),
                booking.getCheckOut(),
                booking.getRoomsBooked(),
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getCreatedAt(),
                booking.getHoldExpiresAt()
        );
    }
}
