
package com.hotelbooking.dto.room;

import com.hotelbooking.entity.Room;
import java.math.BigDecimal;

public record RoomResponse(
        Long id,
        String roomType,
        String description,
        BigDecimal pricePerNight,
        Integer capacity,
        Integer totalRooms
) {
    public static RoomResponse of(Room room) {
        return new RoomResponse(
                room.getId(),
                room.getRoomType(),
                room.getDescription(),
                room.getPricePerNight(),
                room.getCapacity(),
                room.getTotalRooms()
        );
    }
}
