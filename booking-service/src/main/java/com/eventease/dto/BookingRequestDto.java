package com.eventease.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookingRequestDto {

    private Long eventId;

    private String customerName;

    private String customerEmail;

    private String customerMobile;

    private Integer quantity;
}

