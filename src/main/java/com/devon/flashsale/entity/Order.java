package com.devon.flashsale.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing a flash-sale order with lifecycle management.
 */
@Entity
@Table(name = "orders", indexes = {
    @Index(name = "idx_idempotency_key", columnList = "idempotency_key", unique = true),
    @Index(name = "idx_event_id", columnList = "event_id"),
    @Index(name = "idx_status", columnList = "status")
})
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "event_id", nullable = false)
    private Long eventId;
    
    @Column(nullable = false)
    private Integer quantity;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;
    
    @Column(name = "idempotency_key", nullable = false, unique = true)
    private String idempotencyKey;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
    
    @Version
    private Long version;
    
    /**
     * Default constructor required by JPA.
     */
    public Order() {}
    
    /**
     * Constructor for creating a new order.
     *
     * @param eventId the ID of the event this order is for
     * @param quantity the number of seats to reserve
     * @param idempotencyKey unique key to prevent duplicate orders
     * @param expiryMinutes number of minutes until the order expires
     */
    public Order(Long eventId, Integer quantity, String idempotencyKey, int expiryMinutes) {
        this.eventId = eventId;
        this.quantity = quantity;
        this.idempotencyKey = idempotencyKey;
        this.status = OrderStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = LocalDateTime.now().plusMinutes(expiryMinutes);
    }
    
    /**
     * JPA callback to update the modification timestamp before persisting changes.
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * Checks if the order has expired.
     *
     * @return true if the order has passed its expiry time
     */
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }
    
    /**
     * Checks if the order can be confirmed.
     *
     * @return true if the order is pending and not expired
     */
    public boolean canBeConfirmed() {
        return status == OrderStatus.PENDING && !isExpired();
    }
    
    /**
     * Checks if the order can be cancelled.
     *
     * @return true if the order is pending or confirmed
     */
    public boolean canBeCancelled() {
        return status == OrderStatus.PENDING || status == OrderStatus.CONFIRMED;
    }
    
    /**
     * Confirms the order, changing its status to CONFIRMED.
     *
     * @throws IllegalStateException if the order cannot be confirmed
     */
    public void confirm() {
        if (!canBeConfirmed()) {
            throw new IllegalStateException("Order cannot be confirmed in current state: " + status);
        }
        this.status = OrderStatus.CONFIRMED;
        this.expiresAt = null;
    }
    
    /**
     * Cancels the order, changing its status to CANCELLED.
     *
     * @throws IllegalStateException if the order cannot be cancelled
     */
    public void cancel() {
        if (!canBeCancelled()) {
            throw new IllegalStateException("Order cannot be cancelled in current state: " + status);
        }
        this.status = OrderStatus.CANCELLED;
    }
    
    /**
     * Expires the order if it is currently pending.
     */
    public void expire() {
        if (status == OrderStatus.PENDING) {
            this.status = OrderStatus.EXPIRED;
        }
    }
    
    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    
    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
    
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}