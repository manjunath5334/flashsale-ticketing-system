package com.devon.flashsale.dto;

import com.devon.flashsale.entity.Event;

import java.time.LocalDateTime;

/**
 * Response DTO for event information.
 */
public class EventResponse {
    private Long id;
    private String name;
    private Integer totalSeats;
    private Integer remainingSeats;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private boolean active;
    
    /**
     * Default constructor.
     */
    public EventResponse() {}
    
    /**
     * Constructor that creates a response from an Event entity.
     *
     * @param event the event entity to convert
     */
    public EventResponse(Event event) {
        this.id = event.getId();
        this.name = event.getName();
        this.totalSeats = event.getTotalSeats();
        this.remainingSeats = event.getRemainingSeats();
        this.startTime = event.getStartTime();
        this.endTime = event.getEndTime();
        this.active = event.isActive();
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public Integer getTotalSeats() { return totalSeats; }
    public void setTotalSeats(Integer totalSeats) { this.totalSeats = totalSeats; }
    
    public Integer getRemainingSeats() { return remainingSeats; }
    public void setRemainingSeats(Integer remainingSeats) { this.remainingSeats = remainingSeats; }
    
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}