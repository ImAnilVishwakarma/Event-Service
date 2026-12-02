package com.eventease.serviceImpl;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

import com.eventease.dto.TicketIssueResponseDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.eventease.entity.Booking;
import com.eventease.entity.BookingStatus;
import com.eventease.entity.Ticket;
import com.eventease.repository.TicketRepository;

@Service
public class TicketServiceImpl {

    private final TicketRepository ticketRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public TicketServiceImpl(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Transactional
    public TicketIssueResponseDto generateTicket(Booking booking) {

        // 1. Validate booking
        if (booking == null || booking.getId() == null) {
            throw new IllegalArgumentException("Invalid booking.");
        }

        // 2. Only confirmed bookings can receive tickets
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                    "Ticket can only be generated for confirmed bookings.");
        }

        // 3. Prevent duplicate tickets
        if (ticketRepository.findByBookingId(booking.getId()).isPresent()) {
            throw new IllegalStateException(
                    "Ticket already exists for booking ID: " + booking.getId());
        }

        // 4. Generate secure random QR token
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String qrToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // 5. Generate SHA-256 hash
        String qrTokenHash = generateSha256Hash(qrToken);

        // 6. Create ticket
        Ticket ticket = new Ticket();

        ticket.setBookingId(booking.getId());
        ticket.setTicketCode(
                "TKT-" + UUID.randomUUID().toString().replace("-", ""));
        ticket.setQrTokenHash(qrTokenHash);
        ticket.setTotalPersons(booking.getQuantity());
        ticket.setCheckedInCount(0);
        ticket.setStatus("ACTIVE");

        // 7. Save ticket
        Ticket savedTicket = ticketRepository.save(ticket);

        // 8. Return ticket details and original QR token
        TicketIssueResponseDto response = new TicketIssueResponseDto();

        response.setId(savedTicket.getId());
        response.setBookingId(savedTicket.getBookingId());
        response.setTicketCode(savedTicket.getTicketCode());
        response.setQrToken(qrToken);
        response.setTotalPersons(savedTicket.getTotalPersons());
        response.setCheckedInCount(savedTicket.getCheckedInCount());
        response.setRemainingPersons(savedTicket.getTotalPersons());
        response.setStatus(savedTicket.getStatus());
        response.setIssuedAt(savedTicket.getIssuedAt());

        return response;
    }

    private String generateSha256Hash(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    token.getBytes(java.nio.charset.StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is not available.", ex);
        }
    }

    public boolean isValidQrToken(String qrToken) {

        if (qrToken == null || qrToken.isBlank()) {
            return false;
        }

        // Generate SHA-256 hash from original QR token
        String qrTokenHash = generateSha256Hash(qrToken);

        // Check whether hash exists in database
        return ticketRepository
                .findByQrTokenHash(qrTokenHash)
                .isPresent();
    }
}
