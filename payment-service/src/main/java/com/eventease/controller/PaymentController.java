package com.eventease.controller;

import com.eventease.dto.PaymentRequestDto;
import com.eventease.dto.PaymentResponseDto;
import com.eventease.service.PaymentService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponseDto> createPayment(
            @RequestBody PaymentRequestDto request) {

        PaymentResponseDto response =
                paymentService.createPayment(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Mock Payment Success
    @PutMapping("/{paymentId}/success")
    public ResponseEntity<PaymentResponseDto> simulatePaymentSuccess(
            @PathVariable Long paymentId) {

        PaymentResponseDto response =
                paymentService.simulatePaymentSuccess(paymentId);

        return ResponseEntity.ok(response);
    }


    // Mock Payment Failure
    @PutMapping("/{paymentId}/failure")
    public ResponseEntity<PaymentResponseDto> simulatePaymentFailure(
            @PathVariable Long paymentId) {

        PaymentResponseDto response =
                paymentService.simulatePaymentFailure(paymentId);

        return ResponseEntity.ok(response);
    }


}
