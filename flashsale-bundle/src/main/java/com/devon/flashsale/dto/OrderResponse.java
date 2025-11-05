package com.devon.flashsale.dto;

import com.devon.flashsale.entity.Order;
import com.devon.flashsale.entity.OrderStatus;

import java.time.LocalDateTime;

/**
 * Response DTO for order information.
 */
public class OrderResponse {
    private Long id;
    private Long eventId;
    private Integer quantity;
    private OrderStatus status;
    private String idempotencyKey;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    
    /**
     * Default constructor.
     */
    public OrderResponse() {}
    
    /**
     * Constructor that creates a response from an Order entity.
     *
     * @param order the order entity to convert
     */
    public OrderResponse(Order order) {
        this.id = order.getId();
        this.eventId = order.getEventId();
        this.quantity = order.getQuantity();
        this.status = order.getStatus();
        this.idempotencyKey = order.getIdempotencyKey();
        this.createdAt = order.getCreatedAt();
        this.expiresAt = order.getExpiresAt();
    }
    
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
    
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
}