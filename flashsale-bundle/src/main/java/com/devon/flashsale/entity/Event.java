package com.devon.flashsale.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing a flash-sale event with seat inventory management.
 * 
 * <p>This entity uses optimistic locking to handle concurrent seat reservations
 * safely. The {@code @Version} annotation ensures that concurrent modifications
 * are detected and handled appropriately.
 * 
 * <p>Key features:
 * <ul>
 *   <li>Automatic seat inventory tracking</li>
 *   <li>Time-based event activation</li>
 *   <li>Optimistic concurrency control</li>
 *   <li>Atomic seat reservation operations</li>
 * </ul>
 * 
 * @author Flash-Sale Team
 * @since 1.0.0
 */
@Entity
@Table(name = "events")
public class Event {
    
    /** Primary key - auto-generated event identifier */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /** Human-readable event name */
    @Column(nullable = false)
    private String name;
    
    /** Total number of seats available for this event (immutable after creation) */
    @Column(name = "total_seats", nullable = false)
    private Integer totalSeats;
    
    /** 
     * Current number of available seats (decreases with reservations).
     * This field is modified under optimistic locking to prevent overselling.
     */
    @Column(name = "remaining_seats", nullable = false)
    private Integer remainingSeats;
    
    /** 
     * Version field for optimistic locking.
     * Automatically incremented by JPA on each update to detect concurrent modifications.
     */
    @Version
    private Long version;
    
    /** Event start time - orders can only be placed after this time */
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;
    
    /** Event end time - orders cannot be placed after this time */
    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;
    
    /** Timestamp when this event record was created */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    /** Timestamp when this event record was last updated */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    /** Default constructor required by JPA */
    public Event() {}
    
    /**
     * Constructor for creating a new event.
     * 
     * @param name the event name
     * @param totalSeats the total number of seats available
     * @param startTime when the event sale starts
     * @param endTime when the event sale ends
     */
    public Event(String name, Integer totalSeats, LocalDateTime startTime, LocalDateTime endTime) {
        this.name = name;
        this.totalSeats = totalSeats;
        this.remainingSeats = totalSeats; // Initially all seats are available
        this.startTime = startTime;
        this.endTime = endTime;
        this.createdAt = LocalDateTime.now();
    }
    
    /**
     * JPA callback to update the modification timestamp before persisting changes.
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * Checks if the event is currently active (within sale window).
     * 
     * @return true if current time is between start and end time
     */
    public boolean isActive() {
        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(startTime) && now.isBefore(endTime);
    }
    
    /**
     * Checks if the requested number of seats are available.
     * 
     * @param quantity number of seats requested
     * @return true if enough seats are available
     */
    public boolean hasAvailableSeats(int quantity) {
        return remainingSeats >= quantity;
    }
    
    /**
     * Reserves the specified number of seats.
     * 
     * <p>This method is called within a transaction with optimistic locking
     * to ensure thread-safe seat reservation.
     * 
     * @param quantity number of seats to reserve
     * @throws IllegalStateException if not enough seats are available
     */
    public void reserveSeats(int quantity) {
        if (!hasAvailableSeats(quantity)) {
            throw new IllegalStateException("Not enough seats available");
        }
        this.remainingSeats -= quantity;
    }
    
    /**
     * Releases previously reserved seats back to the inventory.
     * 
     * <p>Used when orders are cancelled or expired. Ensures that
     * remaining seats never exceed total seats.
     * 
     * @param quantity number of seats to release
     */
    public void releaseSeats(int quantity) {
        // Ensure we don't exceed total seats due to data inconsistencies
        this.remainingSeats = Math.min(totalSeats, remainingSeats + quantity);
    }
    
    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public Integer getTotalSeats() { return totalSeats; }
    public void setTotalSeats(Integer totalSeats) { this.totalSeats = totalSeats; }
    
    public Integer getRemainingSeats() { return remainingSeats; }
    public void setRemainingSeats(Integer remainingSeats) { this.remainingSeats = remainingSeats; }
    
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
    
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}