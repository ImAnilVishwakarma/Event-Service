package com.eventease.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;

import com.eventease.entity.Ticket;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // Find ticket using booking ID
    Optional<Ticket> findByBookingId(Long bookingId);

    // Find ticket using QR token hash
    Optional<Ticket> findByQrTokenHash(String qrTokenHash);

    // Lock ticket row during check-in
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Ticket t WHERE t.qrTokenHash = :tokenHash")
    Optional<Ticket> findByQrTokenHashForUpdate(
            @Param("tokenHash") String tokenHash);
}

