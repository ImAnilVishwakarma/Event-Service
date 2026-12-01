package com.eventease.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TicketIssueResponseDto {

    private Long id;

    private Long bookingId;

    private String ticketCode;

    private String qrToken;

    private Integer totalPersons;

    private Integer checkedInCount;

    private Integer remainingPersons;

    private String status;

    private LocalDateTime issuedAt;
}
