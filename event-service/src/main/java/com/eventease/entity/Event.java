package com.eventease.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "events")
@Getter
@Setter
@NoArgsConstructor
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_code", nullable = false, unique = true, length = 50)
    private String eventCode;

    @Column(nullable = false, length = 200)
    private String title;

    private String description;

    @Column(name = "venue_name", nullable = false)
    private String venueName;

    @Column(name = "venue_address")
    private String venueAddress;

    private String city;

    @Column(name = "banner_url")
    private String bannerUrl;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @Column(name = "ends_at", nullable = false)
    private LocalDateTime endsAt;

    @Column(name = "total_seats", nullable = false)
    private Integer totalSeats;

    @Column(name = "reserved_seats")
    private Integer reservedSeats = 0;

    @Column(name = "ticket_price", nullable = false,
            precision = 10, scale = 2)
    private BigDecimal ticketPrice;

    @Column(name = "max_seats_per_booking")
    private Integer maxSeatsPerBooking = 5;

    @Column(name = "booking_opens_at")
    private LocalDateTime bookingOpensAt;

    @Column(name = "booking_closes_at")
    private LocalDateTime bookingClosesAt;

    private String status = "DRAFT";

    @Column(name = "created_by_admin_id", nullable = false)
    private Long createdByAdminId;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}