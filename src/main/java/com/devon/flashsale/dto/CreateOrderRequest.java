package com.devon.flashsale.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for creating a new order.
 */
public class CreateOrderRequest {
    @NotNull(message = "Event ID is required")
    private Long eventId;
    
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;
    
    @NotBlank(message = "Idempotency key is required")
    private String idempotencyKey;
    
    /**
     * Default constructor.
     */
    public CreateOrderRequest() {}
    
    /**
     * Constructor with all required fields.
     *
     * @param eventId the ID of the event to book
     * @param quantity the number of seats to reserve
     * @param idempotencyKey unique key to prevent duplicate orders
     */
    public CreateOrderRequest(Long eventId, Integer quantity, String idempotencyKey) {
        this.eventId = eventId;
        this.quantity = quantity;
        this.idempotencyKey = idempotencyKey;
    }
    
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    
    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
}