
package com.hotelbooking.controller;

import com.hotelbooking.dto.booking.BookingRequest;
import com.hotelbooking.dto.booking.BookingResponse;
import com.hotelbooking.service.BookingService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse createBooking(
            @Valid @RequestBody BookingRequest request,
            Authentication authentication) {

        String customerEmail = authentication.getName();

        return bookingService.createBooking(customerEmail, request);
    }
}
