package com.devon.flashsale.controller;

import com.devon.flashsale.dto.CreateEventRequest;
import com.devon.flashsale.dto.EventResponse;
import com.devon.flashsale.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for flash-sale event operations.
 */
@RestController
@RequestMapping("/events")
public class EventController {
    
    private final EventService eventService;
    
    /**
     * Constructs a new EventController with the specified EventService.
     *
     * @param eventService the service to handle event operations
     */
    public EventController(EventService eventService) {
        this.eventService = eventService;
    }
    
    /**
     * Creates a new flash-sale event.
     *
     * @param request the event creation request
     * @return ResponseEntity containing the created event with HTTP 201 status
     */
    @PostMapping
    public ResponseEntity<EventResponse> createEvent(@Valid @RequestBody CreateEventRequest request) {
        EventResponse response = eventService.createEvent(
            request.getName(),
            request.getTotalSeats(),
            request.getStartTime(),
            request.getEndTime()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Retrieves an event by its ID.
     *
     * @param eventId the ID of the event to retrieve
     * @return ResponseEntity containing the event details with HTTP 200 status
     */
    @GetMapping("/{eventId}")
    public ResponseEntity<EventResponse> getEvent(@PathVariable Long eventId) {
        EventResponse response = eventService.getEvent(eventId);
        return ResponseEntity.ok(response);
    }
}