package com.eventease.provider;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Component;

@Component
public class MockPaymentProvider implements PaymentProvider {

    @Override
    public ProviderOrderResponse createOrder(
            Long bookingId,
            BigDecimal amount,
            String currency) {

        // Generate Mock Order ID
        String mockOrderId = "MOCK_ORDER_" +
                UUID.randomUUID().toString();

        // Return Mock Provider Response
        return new ProviderOrderResponse(
                "MOCK",
                mockOrderId,
                "CREATED"
        );
    }
}
