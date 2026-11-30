package com.eventease.dto;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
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

    private String status;
}