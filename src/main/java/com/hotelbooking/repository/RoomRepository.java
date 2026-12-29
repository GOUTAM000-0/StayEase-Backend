
package com.hotelbooking.repository;

import com.hotelbooking.entity.Room;
import com.hotelbooking.entity.HotelStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByHotelId(Long hotelId);

    Optional<Room> findByIdAndHotelOwnerEmail(Long roomId, String email);

    List<Room> findByHotel_IdAndHotel_Status(
            Long hotelId,
            HotelStatus status
    );
}
