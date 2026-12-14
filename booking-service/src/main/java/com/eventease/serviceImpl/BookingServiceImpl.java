package com.eventease.serviceImpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import com.eventease.dto.EventResponseDto;
import com.eventease.dto.BookingRequestDto;
import com.eventease.dto.BookingResponseDto;
import com.eventease.entity.Booking;
import com.eventease.entity.BookingStatus;
import com.eventease.exception.ResourceNotFoundException;
import com.eventease.repository.BookingRepository;
import org.springframework.transaction.annotation.Transactional;
import com.eventease.dto.BookingConfirmationResponseDto;
import com.eventease.dto.TicketIssueResponseDto;

@Service
public class BookingServiceImpl {

    private final RestClient.Builder restClientBuilder;
    private final BookingRepository bookingRepository;
    private final TicketServiceImpl ticketService;
    private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;

    public BookingServiceImpl(
            @Qualifier("loadBalancedRestClientBuilder")
            RestClient.Builder restClientBuilder,
            BookingRepository bookingRepository, TicketServiceImpl ticketService, CircuitBreakerFactory<?, ?> circuitBreakerFactory) {

        this.restClientBuilder = restClientBuilder;
        this.bookingRepository = bookingRepository;
        this.ticketService = ticketService;
        this.circuitBreakerFactory = circuitBreakerFactory;
    }

    // Get Event Details from Event Service
    public EventResponseDto getEventById(Long eventId) {

        return circuitBreakerFactory.create("eventService")
                .run(
                        () -> restClientBuilder.build()
                                .get()
                                .uri("http://EVENT-SERVICE/api/events/{id}", eventId)
                                .retrieve()
                                .body(EventResponseDto.class),

                        ex -> {
                            if (ex instanceof HttpClientErrorException.NotFound) {
                                throw new ResourceNotFoundException(
                                        "Event not found with ID: " + eventId);
                            }

                            throw new IllegalStateException(
                                    "Event service is temporarily unavailable. Please try again later.",
                                    ex);
                        }
                );
    }


    // Create Booking
    public BookingResponseDto createBooking(BookingRequestDto request) {

        // Validate quantity
        if (request.getQuantity() == null
                || request.getQuantity() < 1
                || request.getQuantity() > 5) {

            throw new IllegalArgumentException(
                    "You can book between 1 and 5 seats only.");
        }

        // Validate Event
        EventResponseDto event = getEventById(request.getEventId());

        if (event == null) {
            throw new ResourceNotFoundException("Event not found");
        }

        // Get ticket price
        BigDecimal unitAmount = event.getTicketPrice();

        if (unitAmount == null || unitAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid event ticket price");
        }

        // Calculate total amount
        BigDecimal totalAmount = unitAmount.multiply(
                BigDecimal.valueOf(request.getQuantity()));

        // Create Booking Entity
        Booking booking = new Booking();

        booking.setBookingCode(UUID.randomUUID().toString());
        booking.setEventId(request.getEventId());
        booking.setCustomerName(request.getCustomerName());
        booking.setCustomerEmail(request.getCustomerEmail());
        booking.setCustomerMobile(request.getCustomerMobile());
        booking.setQuantity(request.getQuantity());
        booking.setUnitAmount(unitAmount);
        booking.setTotalAmount(totalAmount);
        booking.setStatus(BookingStatus.PENDING_PAYMENT);
        booking.setAllocationStatus("NOT_ALLOCATED");
        booking.setExpiresAt(LocalDateTime.now().plusMinutes(15));

        // Save Booking
        Booking savedBooking = bookingRepository.save(booking);

        return convertToResponse(savedBooking);
    }

    // Get All Bookings
    public List<BookingResponseDto> getAllBookings() {

        return bookingRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get Booking By ID
    public BookingResponseDto getBookingById(Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with ID: " + id));

        return convertToResponse(booking);
    }

    // Cancel Booking
    public BookingResponseDto cancelBooking(Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with ID: " + id));

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                    "Confirmed booking cannot be cancelled through this operation.");
        }

        if (booking.getStatus() != BookingStatus.PENDING_PAYMENT) {
            throw new IllegalArgumentException(
                    "Only pending payment bookings can be cancelled.");
        }

        booking.setStatus(BookingStatus.CANCELLED);

        Booking updatedBooking = bookingRepository.save(booking);

        return convertToResponse(updatedBooking);
    }

    // Convert Entity to Response DTO
    private BookingResponseDto convertToResponse(Booking booking) {

        BookingResponseDto response = new BookingResponseDto();

        response.setId(booking.getId());
        response.setBookingCode(booking.getBookingCode());
        response.setEventId(booking.getEventId());
        response.setCustomerName(booking.getCustomerName());
        response.setCustomerEmail(booking.getCustomerEmail());
        response.setCustomerMobile(booking.getCustomerMobile());
        response.setQuantity(booking.getQuantity());
        response.setUnitAmount(booking.getUnitAmount());
        response.setTotalAmount(booking.getTotalAmount());
        response.setStatus(booking.getStatus());
        response.setAllocationStatus(booking.getAllocationStatus());
        response.setExpiresAt(booking.getExpiresAt());
        response.setConfirmedAt(booking.getConfirmedAt());
        response.setAllocatedAt(booking.getAllocatedAt());
        response.setCreatedAt(booking.getCreatedAt());

        return response;
    }



    @Transactional
    public BookingConfirmationResponseDto confirmBooking(Long id) {

        // 1. Find booking
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with ID: " + id));

        // 2. Validate booking status
        if (booking.getStatus() != BookingStatus.PENDING_PAYMENT) {
            throw new IllegalArgumentException(
                    "Only pending payment bookings can be confirmed.");
        }

        // 3. Confirm booking
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setConfirmedAt(LocalDateTime.now());

        Booking updatedBooking = bookingRepository.save(booking);

        // 4. Generate ticket automatically
        TicketIssueResponseDto ticket =
                ticketService.generateTicket(updatedBooking);

        // 5. Prepare confirmation response
        BookingConfirmationResponseDto response =
                new BookingConfirmationResponseDto();

        response.setBooking(convertToResponse(updatedBooking));
        response.setTicket(ticket);

        return response;
    }
}