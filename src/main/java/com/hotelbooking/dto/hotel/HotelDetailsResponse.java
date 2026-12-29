
package com.hotelbooking.dto.hotel;

import com.hotelbooking.entity.Hotel;
import com.hotelbooking.entity.HotelStatus;

import java.time.LocalTime;

public record HotelDetailsResponse(
        Long id,
        String name,
        String city,
        String address,
        LocalTime checkInTime,
        LocalTime checkOutTime
) {
    public static HotelDetailsResponse of(Hotel hotel) {
        return new HotelDetailsResponse(
                hotel.getId(),
                hotel.getName(),
                hotel.getCity(),
                hotel.getAddress(),
                hotel.getCheckInTime(),
                hotel.getCheckOutTime()
        );
    }
}
