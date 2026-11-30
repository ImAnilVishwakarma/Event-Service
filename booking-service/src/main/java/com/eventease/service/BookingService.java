package com.eventease.service;

import java.util.List;

import com.eventease.dto.BookingRequestDto;
import com.eventease.dto.BookingResponseDto;
import org.springframework.stereotype.Service;

@Service
public interface BookingService {

    BookingResponseDto createBooking(BookingRequestDto request);

    List<BookingResponseDto> getAllBookings();

    BookingResponseDto getBookingById(Long id);

    BookingResponseDto cancelBooking(Long id);
}
