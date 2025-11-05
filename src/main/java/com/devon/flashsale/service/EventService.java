package com.devon.flashsale.service;

import com.devon.flashsale.dto.EventResponse;
import com.devon.flashsale.entity.Event;
import com.devon.flashsale.exception.FlashSaleException;
import com.devon.flashsale.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Service for managing flash-sale event operations.
 */
@Service
public class EventService {
    
    private final EventRepository eventRepository;
    
    /**
     * Constructs a new EventService with the specified EventRepository.
     *
     * @param eventRepository the repository for event operations
     */
    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }
    
    /**
     * Creates a new flash-sale event.
     *
     * @param name the event name
     * @param totalSeats the total number of seats available
     * @param startTime when the event sale window opens
     * @param endTime when the event sale window closes
     * @return the created event response
     */
    @Transactional
    public EventResponse createEvent(String name, Integer totalSeats, LocalDateTime startTime, LocalDateTime endTime) {
        if (endTime.isBefore(startTime)) {
            throw FlashSaleException.badRequest("End time must be after start time");
        }
        
        Event event = new Event(name, totalSeats, startTime, endTime);
        event = eventRepository.save(event);
        return new EventResponse(event);
    }
    
    /**
     * Retrieves an event by its ID.
     *
     * @param eventId the ID of the event to retrieve
     * @return the event response
     * @throws FlashSaleException if the event is not found
     */
    @Transactional(readOnly = true)
    public EventResponse getEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> FlashSaleException.badRequest("Event not found"));
        return new EventResponse(event);
    }
}