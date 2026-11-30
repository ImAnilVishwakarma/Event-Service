
package com.eventease.serviceImpl;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;

import com.eventease.dto.EventRequestDto;
import com.eventease.dto.EventResponseDto;
import com.eventease.entity.Event;
import com.eventease.repository.EventRepository;
import com.eventease.service.EventService;

@Service
@Transactional
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final ModelMapper modelMapper;

    private static final Set<String> ALLOWED_STATUSES =
            Set.of("DRAFT", "PUBLISHED", "CANCELLED", "COMPLETED");

    public EventServiceImpl(
            EventRepository eventRepository,
            ModelMapper modelMapper) {

        this.eventRepository = eventRepository;
        this.modelMapper = modelMapper;
    }

    // Create Event
    @Override
    public EventResponseDto createEvent(EventRequestDto requestDto) {

        validateEventDates(requestDto);

        if (eventRepository.existsByEventCode(requestDto.getEventCode())) {
            throw new IllegalArgumentException(
                    "Event code already exists"
            );
        }

        // DTO to Entity
        Event event = modelMapper.map(
                requestDto,
                Event.class
        );

        // Important: New entity must have null ID
        event.setId(null);

        System.out.println(
                "Event ID before save: " + event.getId()
        );

        event.setReservedSeats(0);

        event.setStatus(
                requestDto.getStatus() != null
                        ? requestDto.getStatus()
                        : "DRAFT"
        );

        // Save new Event
        Event savedEvent = eventRepository.save(event);

        return mapToResponse(savedEvent);
    }

    // Get All Events
    @Override
    @Transactional(readOnly = true)
    public List<EventResponseDto> getAllEvents() {

        return eventRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Event By ID
    @Override
    @Transactional(readOnly = true)
    public EventResponseDto getEventById(Long id) {

        Event event = eventRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Event not found with ID: " + id
                        )
                );

        return mapToResponse(event);
    }

    // Update Event
    @Override
    public EventResponseDto updateEvent(
            Long id,
            EventRequestDto requestDto) {

        Event event = eventRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Event not found with ID: " + id
                        )
                );

        // Validate dates
        validateEventDates(requestDto);

        // Check duplicate Event Code
        if (eventRepository.existsByEventCodeAndIdNot(
                requestDto.getEventCode(), id)) {

            throw new IllegalArgumentException(
                    "Event code already exists"
            );
        }

        // Preserve existing system-managed values
        Integer reservedSeats = event.getReservedSeats() == null
                ? 0 : event.getReservedSeats();

        Long originalAdminId = event.getCreatedByAdminId();

        String existingStatus = event.getStatus();

        Integer existingMaxSeats = event.getMaxSeatsPerBooking();

        // Validate total seats
        if (requestDto.getTotalSeats() < reservedSeats) {

            throw new IllegalArgumentException(
                    "Total seats cannot be less than reserved seats"
            );
        }

        // Validate maximum booking limit
        Integer maxSeats = requestDto.getMaxSeatsPerBooking();

        if (maxSeats == null) {
            maxSeats = existingMaxSeats == null
                    ? 5 : existingMaxSeats;
        }

        if (maxSeats < 1 || maxSeats > 5) {
            throw new IllegalArgumentException(
                    "Maximum seats per booking must be between 1 and 5"
            );
        }

        // Request DTO to existing Entity
        modelMapper.map(requestDto, event);

        // Restore system-managed fields
        event.setReservedSeats(reservedSeats);

        event.setCreatedByAdminId(originalAdminId);

        event.setMaxSeatsPerBooking(maxSeats);

        // Preserve existing status if not provided
        event.setStatus(
                requestDto.getStatus() == null
                        || requestDto.getStatus().isBlank()
                        ? existingStatus
                        : normalizeStatus(requestDto.getStatus(), existingStatus)
        );

        // Save Updated Event
        return mapToResponse(event);
    }

    // Delete Event - Soft Delete
    @Override
    public void deleteEvent(Long id) {

        Event event = eventRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Event not found with ID: " + id
                        )
                );

        event.setStatus("CANCELLED");

        // No save required
        // Hibernate Dirty Checking will update the entity
    }

    // Date Validation
    private void validateEventDates(EventRequestDto requestDto) {

        if (requestDto.getStartsAt() == null
                || requestDto.getEndsAt() == null) {

            throw new IllegalArgumentException(
                    "Event start and end dates are required"
            );
        }

        if (!requestDto.getEndsAt().isAfter(requestDto.getStartsAt())) {

            throw new IllegalArgumentException(
                    "Event end time must be after start time"
            );
        }

        if (requestDto.getBookingOpensAt() != null
                && requestDto.getBookingClosesAt() != null
                && !requestDto.getBookingClosesAt()
                .isAfter(requestDto.getBookingOpensAt())) {

            throw new IllegalArgumentException(
                    "Booking close time must be after opening time"
            );
        }
    }

    // Status Validation
    private String normalizeStatus(String status, String defaultStatus) {

        if (status == null || status.isBlank()) {
            return defaultStatus;
        }

        String normalizedStatus = status.trim()
                .toUpperCase(Locale.ROOT);

        if (!ALLOWED_STATUSES.contains(normalizedStatus)) {

            throw new IllegalArgumentException(
                    "Invalid event status: " + status
            );
        }

        return normalizedStatus;
    }

    // Entity to Response DTO Mapping
    private EventResponseDto mapToResponse(Event event) {

        // Entity to Response DTO
        EventResponseDto response =
                modelMapper.map(event, EventResponseDto.class);

        // Calculate Available Seats
        int reserved = event.getReservedSeats() == null
                ? 0 : event.getReservedSeats();

        response.setAvailableSeats(
                event.getTotalSeats() - reserved
        );

        return response;
    }
}
