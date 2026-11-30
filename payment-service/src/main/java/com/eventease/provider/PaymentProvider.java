package com.eventease.provider;

import java.math.BigDecimal;

public interface PaymentProvider {

    ProviderOrderResponse createOrder(
            Long bookingId,
            BigDecimal amount,
            String currency
    );
}