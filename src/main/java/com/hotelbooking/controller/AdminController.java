package com.hotelbooking.controller;

import com.hotelbooking.dto.Dtos.*;
import com.hotelbooking.entity.HotelStatus;
import com.hotelbooking.repository.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequestMapping("/api/admin") @Transactional
public class AdminController {
    private final HotelRepository hotels;
    private final UserRepository users;

    public AdminController(HotelRepository hotels, UserRepository users) {
        this.hotels = hotels; this.users = users;
    }

    @GetMapping("/hotels")
    public List<HotelView> hotels() { return hotels.findAll().stream().map(HotelView::of).toList(); }

    @GetMapping("/users")
    public List<UserView> users() { return users.findAll().stream().map(UserView::of).toList(); }

    @PatchMapping("/hotels/{id}/status")
    public HotelView review(@PathVariable Long id, @RequestBody Review in) {
        var hotel = hotels.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hotel not found"));
        if (hotel.getStatus() != HotelStatus.PENDING)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Hotel was already reviewed");
        boolean reject = in.status() == HotelStatus.REJECTED;
        if (!reject && in.status() != HotelStatus.APPROVED)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose approve or reject");
        if (reject && (in.reason() == null || in.reason().isBlank()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Give a reason for rejecting");
        hotel.setStatus(in.status());
        hotel.setRejectReason(reject ? in.reason().trim() : null);
        return HotelView.of(hotel);
    }
}
