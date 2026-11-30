package com.eventease.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.eventease.entity.BookingStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookingResponseDto {

    private Long id;

    private String bookingCode;

    private Long eventId;

    private String customerName;

    private String customerEmail;

    private String customerMobile;

    private Integer quantity;

    private BigDecimal unitAmount;

    private BigDecimal totalAmount;

    private BookingStatus status;

    private String allocationStatus;

    private LocalDateTime expiresAt;

    private LocalDateTime confirmedAt;

    private LocalDateTime allocatedAt;

    private LocalDateTime createdAt;
}

