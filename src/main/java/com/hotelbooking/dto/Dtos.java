package com.hotelbooking.dto;

import com.hotelbooking.entity.*;
import jakarta.validation.constraints.*;
import java.time.LocalTime;
import java.math.BigDecimal;

public class Dtos {
    public record Login(String email, String password) {}
    public record Token(String token, String role) {}
    public record Review(HotelStatus status, String reason) {}
    public record UserView(Long id, String fullName, String email, Role role) {
        public static UserView of(User u) {
            return new UserView(u.getId(), u.getFullName(), u.getEmail(), u.getRole());
        }
    }
    public record HotelView(Long id, String name, String regNo, String city, String address,
                            String ownerName, String ownerEmail, HotelStatus status, String rejectReason) {
        public static HotelView of(Hotel h) {
            return new HotelView(h.getId(), h.getName(), h.getRegNo(), h.getCity(), h.getAddress(),
                    h.getOwner().getFullName(), h.getOwner().getEmail(), h.getStatus(), h.getRejectReason());
        }
    }
    public record Register(
            @NotBlank @Size(max = 100) String fullName,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Pattern(regexp = "\\d{10}") String phone,
            @NotBlank @Size(min = 8, max = 72) String password,
            Role role) {
    }

    public record HotelRegistration(
            @NotBlank @Size(max = 150) String name,
            @NotBlank @Size(max = 50) String regNo,
            @NotBlank @Size(max = 100) String city,
            @NotBlank @Size(max = 500) String address,
            LocalTime checkInTime,
            LocalTime checkOutTime
    ) {}

    public record OwnerHotelView(
            Long id,
            String name,
            String regNo,
            String city,
            String address,
            HotelStatus status,
            String rejectReason,
            LocalTime checkInTime,
            LocalTime checkOutTime
    ) {
        public static OwnerHotelView of(Hotel h) {
            return new OwnerHotelView(
                    h.getId(),
                    h.getName(),
                    h.getRegNo(),
                    h.getCity(),
                    h.getAddress(),
                    h.getStatus(),
                    h.getRejectReason(),
                    h.getCheckInTime(),
                    h.getCheckOutTime()
            );
        }
    }

    public record RoomRegistration(

            @NotBlank
            @Size(max = 80)
            String roomType,

            @Size(max = 500)
            String description,

            @NotNull
            @DecimalMin("0.01")
            BigDecimal pricePerNight,

            @NotNull
            @Min(1)
            Integer capacity,

            @NotNull
            @Min(1)
            Integer totalRooms

    ) {}

    public record RoomView(
            Long id,
            Long hotelId,
            String roomType,
            String description,
            BigDecimal pricePerNight,
            Integer capacity,
            Integer totalRooms
    ) {
        public static RoomView of(com.hotelbooking.entity.Room room) {
            return new RoomView(
                    room.getId(),
                    room.getHotel().getId(),
                    room.getRoomType(),
                    room.getDescription(),
                    room.getPricePerNight(),
                    room.getCapacity(),
                    room.getTotalRooms()
            );
        }
    }
}
