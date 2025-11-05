package com.devon.flashsale.controller;

import com.devon.flashsale.entity.Event;
import com.devon.flashsale.entity.OrderStatus;
import com.devon.flashsale.repository.EventRepository;
import com.devon.flashsale.repository.OrderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class OrderControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private EventRepository eventRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private Event testEvent;
    
    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        eventRepository.deleteAll();
        
        testEvent = new Event("Test Event", 100, 
            LocalDateTime.now().minusHours(1), 
            LocalDateTime.now().plusHours(1));
        testEvent = eventRepository.save(testEvent);
    }
    
    @Test
    void createOrder_Success() throws Exception {
        Map<String, Object> request = new HashMap<>();
        request.put("eventId", testEvent.getId());
        request.put("quantity", 2);
        request.put("idempotencyKey", "test-key-123");
        
        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.eventId").value(testEvent.getId()))
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.status").value(OrderStatus.PENDING.toString()))
                .andExpect(jsonPath("$.idempotencyKey").value("test-key-123"));
    }
    
    @Test
    void createOrder_IdempotencyCheck() throws Exception {
        Map<String, Object> request = new HashMap<>();
        request.put("eventId", testEvent.getId());
        request.put("quantity", 2);
        request.put("idempotencyKey", "duplicate-key");
        
        // First request
        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
        
        // Second request with same idempotency key
        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idempotencyKey").value("duplicate-key"));
    }
    
    @Test
    void createOrder_ValidationError() throws Exception {
        Map<String, Object> request = new HashMap<>();
        request.put("eventId", testEvent.getId());
        request.put("quantity", 0); // Invalid quantity
        request.put("idempotencyKey", "test-key");
        
        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.quantity").exists());
    }
    
    @Test
    void createOrder_EventNotFound() throws Exception {
        Map<String, Object> request = new HashMap<>();
        request.put("eventId", 999L);
        request.put("quantity", 2);
        request.put("idempotencyKey", "test-key");
        
        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Event not found"));
    }
}