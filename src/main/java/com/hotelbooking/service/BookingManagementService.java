
package com.hotelbooking.service;

import com.hotelbooking.dto.booking.BookingDetailsResponse;
import com.hotelbooking.entity.Booking;
import com.hotelbooking.entity.BookingStatus;
import com.hotelbooking.repository.BookingRepository;
import com.hotelbooking.repository.RoomRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class BookingManagementService {

    private final BookingRepository bookings;
    private final RoomRepository rooms;

    public BookingManagementService(
            BookingRepository bookings,
            RoomRepository rooms) {
        this.bookings = bookings;
        this.rooms = rooms;
    }

    @Transactional(readOnly = true)
    public List<BookingDetailsResponse> getMyBookings(String customerEmail) {

        return bookings.findByCustomerEmailOrderByCreatedAtDesc(customerEmail)
                .stream()
                .map(BookingDetailsResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookingDetailsResponse getBookingDetails(
            Long bookingId,
            String customerEmail) {

        Booking booking = bookings.findByIdAndCustomerEmail(
                        bookingId, customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"));

        return BookingDetailsResponse.from(booking);
    }


    @Transactional
    public BookingDetailsResponse cancelBooking(
            Long bookingId,
            String customerEmail) {

        // 1. Verify that the booking belongs to this customer.
        Booking initialBooking = bookings.findByIdAndCustomerEmail(
                        bookingId, customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"));

        // 2. Lock the room first.
        rooms.findByIdForUpdate(initialBooking.getRoom().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Room not found"));

        // 3. Lock the booking after acquiring the room lock.
        Booking booking = bookings.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"));

        // 4. Verify ownership again after acquiring the lock.
        if (!booking.getCustomer().getEmail().equals(customerEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Booking not found");
        }

        // 5. Check whether cancellation is allowed.
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Booking is already cancelled");
        }

        if (booking.getStatus() == BookingStatus.FAILED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Failed booking cannot be cancelled");
        }

        if (!booking.getCheckIn().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Booking cannot be cancelled on or after check-in date");
        }

        if (booking.getStatus() != BookingStatus.PENDING
                && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Booking cannot be cancelled");
        }

        // 6. Cancel the booking.
        booking.setStatus(BookingStatus.CANCELLED);

        return BookingDetailsResponse.from(booking);
    }
}
