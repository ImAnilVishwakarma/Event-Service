package com.eventease.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class EventResponseDto {

    private Long id;

    private String eventCode;

    private String title;

    private String description;

    private String venueName;

    private String venueAddress;

    private String city;

    private String bannerUrl;

    private LocalDateTime startsAt;

    private LocalDateTime endsAt;

    private Integer totalSeats;

    private Integer reservedSeats;

    private Integer availableSeats;

    private BigDecimal ticketPrice;

    private Integer maxSeatsPerBooking;

    private LocalDateTime bookingOpensAt;

    private LocalDateTime bookingClosesAt;

    private String status;

    private Long createdByAdminId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}