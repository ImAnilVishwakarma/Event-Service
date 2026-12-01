
package com.eventease.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.eventease.eums.PaymentStatus;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponseDto {

    private Long id;

    private Long bookingId;

    private String paymentProvider;

    private String providerOrderId;

    private String providerPaymentId;

    private BigDecimal amount;

    private String currency;

    private PaymentStatus status;

    private Boolean signatureVerified;

    private String paymentMethod;

    private String failureReason;

    private LocalDateTime paidAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private BookingConfirmationResponseDto bookingConfirmation;
}
