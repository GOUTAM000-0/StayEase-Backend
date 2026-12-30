
package com.hotelbooking.service;

import com.hotelbooking.dto.booking.BookingRequest;
import com.hotelbooking.dto.booking.BookingResponse;
import com.hotelbooking.entity.Booking;
import com.hotelbooking.entity.BookingStatus;
import com.hotelbooking.entity.HotelStatus;
import com.hotelbooking.entity.Role;
import com.hotelbooking.repository.BookingRepository;
import com.hotelbooking.repository.RoomRepository;
import com.hotelbooking.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class BookingService {

    private static final long HOLD_DURATION_MINUTES = 10;

    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final UserRepository users;

    public BookingService(
            BookingRepository bookings,
            RoomRepository rooms,
            UserRepository users) {
        this.bookings = bookings;
        this.rooms = rooms;
        this.users = users;
    }

    @Transactional
    public BookingResponse createBooking(
            String customerEmail,
            BookingRequest request) {

        // 1. Validate booking dates
        if (request.checkIn() == null || request.checkOut() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Check-in and check-out dates are required");
        }

        if (request.checkIn().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Check-in date cannot be in the past");
        }

        if (!request.checkOut().isAfter(request.checkIn())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Check-out date must be after check-in date");
        }

        if (request.roomsBooked() == null || request.roomsBooked() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Number of rooms must be greater than zero");
        }

        // 2. Identify the customer from JWT email
        var customer = users.findByEmail(customerEmail)
                .filter(user -> user.getRole() == Role.CUSTOMER)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Only customers can create bookings"));

        // 3. Find room and verify hotel approval
        var room = rooms.findByIdForUpdate(request.roomId())
                .filter(r -> r.getHotel().getStatus() == HotelStatus.APPROVED)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Approved hotel room not found"));

        // 4. Calculate available inventory
        LocalDateTime now = LocalDateTime.now();

        Long bookedRooms = bookings.getBookedRooms(
                room.getId(),
                request.checkIn(),
                request.checkOut(),
                now);

        int availableRooms = Math.max(
                0,
                room.getTotalRooms() - bookedRooms.intValue());

        if (availableRooms < request.roomsBooked()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Not enough rooms available");
        }

        // 5. Calculate total booking amount
        long totalNights = ChronoUnit.DAYS.between(
                request.checkIn(),
                request.checkOut());

        BigDecimal totalAmount = room.getPricePerNight()
                .multiply(BigDecimal.valueOf(totalNights))
                .multiply(BigDecimal.valueOf(request.roomsBooked()));

        // 6. Create temporary booking hold
        LocalDateTime holdExpiresAt =
                now.plusMinutes(HOLD_DURATION_MINUTES);

        Booking booking = Booking.builder()
                .customer(customer)
                .room(room)
                .checkIn(request.checkIn())
                .checkOut(request.checkOut())
                .roomsBooked(request.roomsBooked())
                .totalAmount(totalAmount)
                .status(BookingStatus.PENDING)
                .holdExpiresAt(holdExpiresAt)
                .build();

        Booking savedBooking = bookings.save(booking);

        // 7. Return booking response
        return BookingResponse.from(savedBooking);
    }
}
