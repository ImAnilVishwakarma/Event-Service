package com.eventease.service;

import com.eventease.dto.PaymentRequestDto;
import com.eventease.dto.PaymentResponseDto;

public interface PaymentService {

    PaymentResponseDto createPayment(PaymentRequestDto request);
    PaymentResponseDto simulatePaymentSuccess(Long paymentId);
    PaymentResponseDto simulatePaymentFailure(Long paymentId);
}
