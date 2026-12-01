package com.eventease.serviceImpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.eventease.dto.BookingConfirmationResponseDto;
import com.eventease.exception.ResourceNotFoundException;
import com.eventease.provider.PaymentProvider;
import com.eventease.provider.ProviderOrderResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import com.eventease.dto.BookingResponseDto;
import com.eventease.dto.PaymentRequestDto;
import com.eventease.dto.PaymentResponseDto;
import com.eventease.entity.Payment;
import com.eventease.eums.PaymentStatus;
import com.eventease.repository.PaymentRepository;
import com.eventease.service.PaymentService;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final RestClient.Builder restClientBuilder;

    private final PaymentRepository paymentRepository;

    private final PaymentProvider paymentProvider;

    public PaymentServiceImpl(
            @Qualifier("loadBalancedRestClientBuilder")
            RestClient.Builder restClientBuilder,
            PaymentRepository paymentRepository,
            PaymentProvider paymentProvider) {

        this.restClientBuilder = restClientBuilder;
        this.paymentRepository = paymentRepository;
        this.paymentProvider = paymentProvider;
    }

    // Fetch booking details from Booking Service
    private BookingResponseDto getBookingById(Long bookingId) {

        try {

            return restClientBuilder.build()
                    .get()
                    .uri(
                            "http://BOOKING-SERVICE/api/bookings/{id}",
                            bookingId
                    )
                    .retrieve()
                    .body(BookingResponseDto.class);

        } catch (HttpClientErrorException.NotFound ex) {

            throw new IllegalArgumentException(
                    "Booking not found with ID: " + bookingId
            );
        }
    }

    // Create Payment
    @Override
    public PaymentResponseDto createPayment(
            PaymentRequestDto request) {

        if (request.getBookingId() == null) {
            throw new IllegalArgumentException(
                    "Booking ID is required.");
        }

        if (request.getPaymentMethod() == null
                || request.getPaymentMethod().isBlank()) {

            throw new IllegalArgumentException(
                    "Payment method is required.");
        }

        // Fetch booking from Booking Service
        BookingResponseDto booking =
                getBookingById(request.getBookingId());

        if (booking == null) {
            throw new IllegalArgumentException(
                    "Booking not found.");
        }

        // Validate booking status
        if (!"PENDING_PAYMENT".equals(booking.getStatus())) {

            throw new IllegalArgumentException(
                    "Payment can only be initiated for pending bookings.");
        }

        // Get amount from Booking Service
        BigDecimal amount = booking.getTotalAmount();

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Invalid booking amount.");
        }

        // Create order through Mock Payment Provider
        ProviderOrderResponse providerResponse =
                paymentProvider.createOrder(
                        booking.getId(),
                        amount,
                        "INR"
                );

        // Create Payment Entity
        Payment payment = new Payment();

        payment.setBookingId(booking.getId());

        payment.setPaymentProvider(
                providerResponse.getProvider()
        );

        payment.setProviderOrderId(
                providerResponse.getProviderOrderId()
        );

        payment.setAmount(amount);

        payment.setCurrency("INR");

        payment.setStatus(PaymentStatus.CREATED);

        payment.setSignatureVerified(false);

        payment.setPaymentMethod(request.getPaymentMethod());

        // Save Payment
        Payment savedPayment =
                paymentRepository.save(payment);

        return convertToResponse(savedPayment);
    }

    // Convert Entity to Response DTO
    private PaymentResponseDto convertToResponse(
            Payment payment) {

        PaymentResponseDto response =
                new PaymentResponseDto();

        response.setId(payment.getId());
        response.setBookingId(payment.getBookingId());
        response.setPaymentProvider(payment.getPaymentProvider());
        response.setProviderOrderId(payment.getProviderOrderId());
        response.setProviderPaymentId(payment.getProviderPaymentId());
        response.setAmount(payment.getAmount());
        response.setCurrency(payment.getCurrency());
        response.setStatus(payment.getStatus());
        response.setSignatureVerified(payment.getSignatureVerified());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setFailureReason(payment.getFailureReason());
        response.setPaidAt(payment.getPaidAt());
        response.setCreatedAt(payment.getCreatedAt());
        response.setUpdatedAt(payment.getUpdatedAt());

        return response;
    }


    @Override
    public PaymentResponseDto simulatePaymentSuccess(Long paymentId) {

        // 1. Find payment
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payment not found with ID: " + paymentId));

        // 2. Validate payment status
        if (payment.getStatus() != PaymentStatus.CREATED) {
            throw new IllegalArgumentException(
                    "Only CREATED payments can be marked as SUCCESS.");
        }

        // 3. Confirm booking and receive ticket details
        BookingConfirmationResponseDto confirmationResponse;

        try {

            confirmationResponse = restClientBuilder.build()
                    .put()
                    .uri(
                            "http://BOOKING-SERVICE/api/bookings/{id}/confirm",
                            payment.getBookingId()
                    )
                    .retrieve()
                    .body(BookingConfirmationResponseDto.class);

        } catch (HttpClientErrorException.NotFound ex) {

            throw new ResourceNotFoundException(
                    "Booking not found with ID: " + payment.getBookingId());
        }

        if (confirmationResponse == null
                || confirmationResponse.getTicket() == null) {
            throw new IllegalStateException(
                    "Booking confirmed but ticket response was not received.");
        }

        // 4. Update payment details
        payment.setStatus(PaymentStatus.SUCCESS);

        payment.setProviderPaymentId(
                "MOCK_PAYMENT_" + java.util.UUID.randomUUID()
        );

        payment.setPaidAt(LocalDateTime.now());

        // 5. Save payment
        Payment updatedPayment = paymentRepository.save(payment);

        // 6. Prepare payment response
        PaymentResponseDto response = convertToResponse(updatedPayment);

        // 7. Attach booking and ticket details
        response.setBookingConfirmation(confirmationResponse);

        return response;
    }


    @Override
    public PaymentResponseDto simulatePaymentFailure(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payment not found with ID: " + paymentId));

        if (payment.getStatus() != PaymentStatus.CREATED) {
            throw new IllegalArgumentException(
                    "Only CREATED payments can be marked as FAILED.");
        }

        payment.setStatus(PaymentStatus.FAILED);

        payment.setFailureReason(
                "Mock payment failed for testing.");

        Payment updatedPayment = paymentRepository.save(payment);

        return convertToResponse(updatedPayment);
    }

}