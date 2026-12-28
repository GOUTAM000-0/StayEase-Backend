package com.hotelbooking.entity;

import jakarta.persistence.*;
import java.time.LocalTime;
import lombok.*;

@Entity @Table(name = "hotels") @Getter @Setter
public class Hotel {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) private User owner;
    @Column(nullable = false) private String name;
    @Column(unique = true, nullable = false) private String regNo;
    private String city;
    private String address;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private HotelStatus status = HotelStatus.PENDING;
    private String rejectReason;
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
}
