
package com.hotelbooking.controller;

import com.hotelbooking.dto.booking.BookingDetailsResponse;
import com.hotelbooking.service.BookingManagementService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingManagementController {

    private final BookingManagementService bookingManagementService;

    public BookingManagementController(
            BookingManagementService bookingManagementService) {
        this.bookingManagementService = bookingManagementService;
    }

    // Get all bookings belonging to the logged-in customer.
    @GetMapping("/my-bookings")
    public List<BookingDetailsResponse> getMyBookings(
            Authentication authentication) {

        return bookingManagementService.getMyBookings(
                authentication.getName());
    }

    // Get details of one booking.
    @GetMapping("/{bookingId}")
    public BookingDetailsResponse getBookingDetails(
            @PathVariable Long bookingId,
            Authentication authentication) {

        return bookingManagementService.getBookingDetails(
                bookingId,
                authentication.getName());
    }

    // Cancel a booking.
    @PatchMapping("/{bookingId}/cancel")
    @ResponseStatus(HttpStatus.OK)
    public BookingDetailsResponse cancelBooking(
            @PathVariable Long bookingId,
            Authentication authentication) {

        return bookingManagementService.cancelBooking(
                bookingId,
                authentication.getName());
    }
}
