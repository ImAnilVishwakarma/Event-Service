package com.eventease.repository;

import com.eventease.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    boolean existsByProviderOrderId(String providerOrderId);
}