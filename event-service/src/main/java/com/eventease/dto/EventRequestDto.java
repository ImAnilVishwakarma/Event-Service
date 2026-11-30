package com.eventease.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class EventRequestDto {

    @NotBlank(message = "Event code is required")
    private String eventCode;

    @NotBlank(message = "Event title is required")
    private String title;

    private String description;

    @NotBlank(message = "Venue name is required")
    private String venueName;

    private String venueAddress;

    private String city;

    private String bannerUrl;

    @NotNull(message = "Event start date is required")
    private LocalDateTime startsAt;

    @NotNull(message = "Event end date is required")
    private LocalDateTime endsAt;

    @NotNull(message = "Total seats are required")
    @Min(value = 1, message = "At least one seat is required")
    private Integer totalSeats;

    @NotNull(message = "Ticket price is required")
    @DecimalMin(value = "0.0", message = "Price cannot be negative")
    private BigDecimal ticketPrice;

    @Min(1)
    @Max(5)
    private Integer maxSeatsPerBooking = 5;

    private LocalDateTime bookingOpensAt;

    private LocalDateTime bookingClosesAt;

    private String status;

    @NotNull(message = "Admin ID is required")
    @Positive
    private Long createdByAdminId;

}