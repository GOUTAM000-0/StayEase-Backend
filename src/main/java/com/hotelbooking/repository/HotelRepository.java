
package com.hotelbooking.repository;

import com.hotelbooking.entity.Hotel;
import com.hotelbooking.entity.HotelStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface HotelRepository extends JpaRepository<Hotel, Long> {

    List<Hotel> findByOwnerEmail(String email);

    List<Hotel> findByStatusAndCityContainingIgnoreCase(
            HotelStatus status,
            String city
    );

    Optional<Hotel> findByIdAndStatus(
            Long id,
            HotelStatus status
    );
}
