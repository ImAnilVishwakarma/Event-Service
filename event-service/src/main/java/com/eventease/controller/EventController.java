package com.eventease.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.eventease.dto.EventRequestDto;
import com.eventease.dto.EventResponseDto;
import com.eventease.service.EventService;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    // Create Event
    @PostMapping
    public ResponseEntity<EventResponseDto> createEvent(
            @Valid @RequestBody EventRequestDto requestDto) {

        EventResponseDto response = eventService.createEvent(requestDto);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Get All Events
    @GetMapping
    public ResponseEntity<List<EventResponseDto>> getAllEvents() {

        List<EventResponseDto> events = eventService.getAllEvents();

        return ResponseEntity.ok(events);
    }

    // Get Event By ID
    /*@GetMapping("/{id:\\\\d+}")
    public ResponseEntity<EventResponseDto> getEventById(
            @PathVariable Long id) {

        EventResponseDto response = eventService.getEventById(id);

        return ResponseEntity.ok(response);
    }*/

    // Get Event By ID
    @GetMapping("/{id}")
    public ResponseEntity<EventResponseDto> getEventById(
            @PathVariable Long id) {

        EventResponseDto response = eventService.getEventById(id);

        return ResponseEntity.ok(response);
    }

    // Update Event
    @PutMapping("/{id}")
    public ResponseEntity<EventResponseDto> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventRequestDto requestDto) {

        EventResponseDto response =
                eventService.updateEvent(id, requestDto);

        return ResponseEntity.ok(response);
    }

    // Delete Event (Soft Delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEvent(@PathVariable Long id) {

        eventService.deleteEvent(id);

        return ResponseEntity.ok("Event cancelled successfully");
    }
    @GetMapping("/active")
    public ResponseEntity<List<EventResponseDto>> getActiveEvents() {

        List<EventResponseDto> activeEvents = eventService.getAllEvents()
                .stream()
                .filter(event -> "ACTIVE".equalsIgnoreCase(event.getStatus()))
                .toList();
        return ResponseEntity.ok(activeEvents);
    }
}