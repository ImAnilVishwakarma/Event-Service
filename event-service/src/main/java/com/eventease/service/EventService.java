package com.eventease.service;

import java.util.List;

import com.eventease.dto.EventRequestDto;
import com.eventease.dto.EventResponseDto;

public interface EventService {

    EventResponseDto createEvent(EventRequestDto requestDto);

    List<EventResponseDto> getAllEvents();

    EventResponseDto getEventById(Long id);

    EventResponseDto updateEvent(Long id, EventRequestDto requestDto);

    void deleteEvent(Long id);
}