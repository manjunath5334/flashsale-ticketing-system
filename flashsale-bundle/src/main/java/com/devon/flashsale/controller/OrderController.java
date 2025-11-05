package com.devon.flashsale.controller;

import com.devon.flashsale.dto.CreateOrderRequest;
import com.devon.flashsale.dto.OrderResponse;
import com.devon.flashsale.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for flash-sale order management operations.
 */
@RestController
@RequestMapping("/orders")
public class OrderController {
    
    private final OrderService orderService;
    
    /**
     * Constructs a new OrderController with the specified OrderService.
     *
     * @param orderService the service to handle order operations
     */
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    /**
     * Creates a new order for a flash-sale event.
     *
     * @param request the order creation request containing event ID, quantity, and idempotency key
     * @return ResponseEntity containing the created order with HTTP 201 status
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponse response = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Confirms a pending order.
     *
     * @param orderId the ID of the order to confirm
     * @return ResponseEntity containing the confirmed order with HTTP 200 status
     */
    @PostMapping("/{orderId}/confirm")
    public ResponseEntity<OrderResponse> confirmOrder(@PathVariable Long orderId) {
        OrderResponse response = orderService.confirmOrder(orderId);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Cancels an existing order and releases reserved seats.
     *
     * @param orderId the ID of the order to cancel
     * @return ResponseEntity containing the cancelled order with HTTP 200 status
     */
    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable Long orderId) {
        OrderResponse response = orderService.cancelOrder(orderId);
        return ResponseEntity.ok(response);
    }
}