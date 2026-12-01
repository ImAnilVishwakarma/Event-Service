
package com.eventease.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.eventease.dto.BookingRequestDto;
import com.eventease.dto.BookingResponseDto;
import com.eventease.serviceImpl.BookingServiceImpl;
import com.eventease.dto.BookingConfirmationResponseDto;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingServiceImpl bookingService;

    public BookingController(BookingServiceImpl bookingService) {
        this.bookingService = bookingService;
    }

    // Create a new booking
    @PostMapping
    public ResponseEntity<BookingResponseDto> createBooking(
            @RequestBody BookingRequestDto request) {

        BookingResponseDto response =
                bookingService.createBooking(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get all bookings
    @GetMapping
    public ResponseEntity<List<BookingResponseDto>> getAllBookings() {

        List<BookingResponseDto> bookings =
                bookingService.getAllBookings();

        return ResponseEntity.ok(bookings);
    }

    // Get booking by ID
    @GetMapping("/{id}")
    public ResponseEntity<BookingResponseDto> getBookingById(
            @PathVariable Long id) {

        BookingResponseDto response =
                bookingService.getBookingById(id);

        return ResponseEntity.ok(response);
    }

    // Cancel booking
    @PutMapping("/{id}/cancel")
    public ResponseEntity<BookingResponseDto> cancelBooking(
            @PathVariable Long id) {

        BookingResponseDto response =
                bookingService.cancelBooking(id);

        return ResponseEntity.ok(response);
    }


    // Confirm booking after successful payment
    @PutMapping("/{id}/confirm")
    public ResponseEntity<BookingResponseDto> confirmBooking(
            @PathVariable Long id) {

        BookingResponseDto response =
                bookingService.confirmBooking(id);

        return ResponseEntity.ok(response);
    }

}
