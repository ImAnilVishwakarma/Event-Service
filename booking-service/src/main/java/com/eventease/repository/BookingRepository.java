package com.eventease.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eventease.entity.Booking;

public interface BookingRepository
        extends JpaRepository<Booking, Long> {

    boolean existsByBookingCode(String bookingCode);
}

