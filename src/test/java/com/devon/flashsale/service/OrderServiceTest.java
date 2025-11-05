package com.devon.flashsale.service;

import com.devon.flashsale.dto.CreateOrderRequest;
import com.devon.flashsale.dto.OrderResponse;
import com.devon.flashsale.entity.Event;
import com.devon.flashsale.entity.Order;
import com.devon.flashsale.entity.OrderStatus;
import com.devon.flashsale.exception.FlashSaleException;
import com.devon.flashsale.repository.EventRepository;
import com.devon.flashsale.repository.OrderRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    
    @Mock
    private OrderRepository orderRepository;
    
    @Mock
    private EventRepository eventRepository;
    
    private OrderService orderService;
    
    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, eventRepository, new SimpleMeterRegistry());
    }
    
    @Test
    void createOrder_Success() {
        // Given
        CreateOrderRequest request = new CreateOrderRequest(1L, 2, "test-key");
        Event event = new Event("Test Event", 100, LocalDateTime.now().minusHours(1), LocalDateTime.now().plusHours(1));
        event.setId(1L);
        
        when(orderRepository.findByIdempotencyKey("test-key")).thenReturn(Optional.empty());
        when(eventRepository.findByIdWithLock(1L)).thenReturn(Optional.of(event));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(1L);
            return order;
        });
        
        // When
        OrderResponse response = orderService.createOrder(request);
        
        // Then
        assertNotNull(response);
        assertEquals(1L, response.getEventId());
        assertEquals(2, response.getQuantity());
        assertEquals(OrderStatus.PENDING, response.getStatus());
        verify(eventRepository).save(event);
        assertEquals(98, event.getRemainingSeats());
    }
    
    @Test
    void createOrder_IdempotencyKeyExists() {
        // Given
        CreateOrderRequest request = new CreateOrderRequest(1L, 2, "existing-key");
        Order existingOrder = new Order(1L, 2, "existing-key", 10);
        existingOrder.setId(1L);
        
        when(orderRepository.findByIdempotencyKey("existing-key")).thenReturn(Optional.of(existingOrder));
        
        // When
        OrderResponse response = orderService.createOrder(request);
        
        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(eventRepository, never()).findByIdWithLock(any());
    }
    
    @Test
    void createOrder_EventNotFound() {
        // Given
        CreateOrderRequest request = new CreateOrderRequest(999L, 2, "test-key");
        
        when(orderRepository.findByIdempotencyKey("test-key")).thenReturn(Optional.empty());
        when(eventRepository.findByIdWithLock(999L)).thenReturn(Optional.empty());
        
        // When & Then
        FlashSaleException exception = assertThrows(FlashSaleException.class, 
            () -> orderService.createOrder(request));
        assertEquals("Event not found", exception.getMessage());
        assertEquals(400, exception.getStatusCode());
    }
    
    @Test
    void createOrder_EventNotActive() {
        // Given
        CreateOrderRequest request = new CreateOrderRequest(1L, 2, "test-key");
        Event event = new Event("Test Event", 100, LocalDateTime.now().plusHours(1), LocalDateTime.now().plusHours(2));
        event.setId(1L);
        
        when(orderRepository.findByIdempotencyKey("test-key")).thenReturn(Optional.empty());
        when(eventRepository.findByIdWithLock(1L)).thenReturn(Optional.of(event));
        
        // When & Then
        FlashSaleException exception = assertThrows(FlashSaleException.class, 
            () -> orderService.createOrder(request));
        assertEquals("Event is not active", exception.getMessage());
        assertEquals(422, exception.getStatusCode());
    }
    
    @Test
    void createOrder_NotEnoughSeats() {
        // Given
        CreateOrderRequest request = new CreateOrderRequest(1L, 10, "test-key");
        Event event = new Event("Test Event", 100, LocalDateTime.now().minusHours(1), LocalDateTime.now().plusHours(1));
        event.setId(1L);
        event.setRemainingSeats(5);
        
        when(orderRepository.findByIdempotencyKey("test-key")).thenReturn(Optional.empty());
        when(eventRepository.findByIdWithLock(1L)).thenReturn(Optional.of(event));
        
        // When & Then
        FlashSaleException exception = assertThrows(FlashSaleException.class, 
            () -> orderService.createOrder(request));
        assertEquals("Not enough seats available", exception.getMessage());
        assertEquals(409, exception.getStatusCode());
    }
    
    @Test
    void confirmOrder_Success() {
        // Given
        Order order = new Order(1L, 2, "test-key", 10);
        order.setId(1L);
        
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        
        // When
        OrderResponse response = orderService.confirmOrder(1L);
        
        // Then
        assertNotNull(response);
        assertEquals(OrderStatus.CONFIRMED, response.getStatus());
        assertNull(response.getExpiresAt());
    }
    
    @Test
    void cancelOrder_Success() {
        // Given
        Order order = new Order(1L, 2, "test-key", 10);
        order.setId(1L);
        Event event = new Event("Test Event", 100, LocalDateTime.now().minusHours(1), LocalDateTime.now().plusHours(1));
        event.setId(1L);
        event.setRemainingSeats(98);
        
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(eventRepository.findByIdWithLock(1L)).thenReturn(Optional.of(event));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        
        // When
        OrderResponse response = orderService.cancelOrder(1L);
        
        // Then
        assertNotNull(response);
        assertEquals(OrderStatus.CANCELLED, response.getStatus());
        assertEquals(100, event.getRemainingSeats());
    }
}