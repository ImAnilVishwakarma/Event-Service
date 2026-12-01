package com.eventease.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookingConfirmationResponseDto extends BookingResponseDto {

    private BookingResponseDto booking;

    private TicketIssueResponseDto ticket;
}
