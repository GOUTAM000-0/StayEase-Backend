
package com.hotelbooking.repository;

import com.hotelbooking.entity.Booking;
import com.hotelbooking.entity.BookingStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("""
            SELECT COALESCE(SUM(b.roomsBooked), 0)
            FROM Booking b
            WHERE b.room.id = :roomId
            AND b.checkIn < :checkOut
            AND b.checkOut > :checkIn
            AND (
                b.status = com.hotelbooking.entity.BookingStatus.CONFIRMED
                OR (
                    b.status = com.hotelbooking.entity.BookingStatus.PENDING
                    AND b.holdExpiresAt > :now
                )
            )
            """)
    Long getBookedRooms(
            @Param("roomId") Long roomId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("now") LocalDateTime now
    );

    List<Booking> findByCustomerEmailOrderByCreatedAtDesc(String email);

    Optional<Booking> findByIdAndCustomerEmail(Long bookingId, String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.id = :bookingId")
    Optional<Booking> findByIdForUpdate(
            @Param("bookingId") Long bookingId
    );
}
