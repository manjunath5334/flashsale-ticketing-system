package com.devon.flashsale;

import com.devon.flashsale.dto.CreateOrderRequest;
import com.devon.flashsale.dto.OrderResponse;
import com.devon.flashsale.entity.Event;
import com.devon.flashsale.entity.OrderStatus;
import com.devon.flashsale.repository.EventRepository;
import com.devon.flashsale.repository.OrderRepository;
import com.devon.flashsale.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class ConcurrencyTest {
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private EventRepository eventRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    private Event testEvent;
    
    @BeforeEach
    @Transactional
    void setUp() {
        orderRepository.deleteAll();
        eventRepository.deleteAll();
        
        testEvent = new Event("Concurrency Test Event", 50, 
            LocalDateTime.now().minusHours(1), 
            LocalDateTime.now().plusHours(1));
        testEvent = eventRepository.save(testEvent);
    }
    
    @Test
    void testConcurrentOrderCreation_NoOverselling() throws InterruptedException {
        int numberOfThreads = 100;
        int ordersPerThread = 1;
        int totalSeats = testEvent.getTotalSeats();
        
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch latch = new CountDownLatch(numberOfThreads);
        AtomicInteger successfulOrders = new AtomicInteger(0);
        AtomicInteger failedOrders = new AtomicInteger(0);
        
        // Submit concurrent order creation tasks
        IntStream.range(0, numberOfThreads).forEach(i -> {
            executor.submit(() -> {
                try {
                    CreateOrderRequest request = new CreateOrderRequest(
                        testEvent.getId(), 
                        ordersPerThread, 
                        "key-" + i + "-" + System.nanoTime()
                    );
                    
                    OrderResponse response = orderService.createOrder(request);
                    if (response.getStatus() == OrderStatus.PENDING) {
                        successfulOrders.incrementAndGet();
                    }
                } catch (Exception e) {
                    failedOrders.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        });
        
        // Wait for all threads to complete
        assertTrue(latch.await(30, TimeUnit.SECONDS), "Test should complete within 30 seconds");
        executor.shutdown();
        
        // Verify results
        Event updatedEvent = eventRepository.findById(testEvent.getId()).orElseThrow();
        int actualSuccessfulOrders = successfulOrders.get();
        int expectedRemainingSeats = totalSeats - actualSuccessfulOrders;
        
        assertEquals(expectedRemainingSeats, updatedEvent.getRemainingSeats(), 
            "Remaining seats should match successful orders");
        
        assertTrue(actualSuccessfulOrders <= totalSeats, 
            "Should not oversell seats");
        
        assertTrue(actualSuccessfulOrders > 0, 
            "At least some orders should succeed");
        
        System.out.printf("Concurrency Test Results:%n" +
            "Total Threads: %d%n" +
            "Successful Orders: %d%n" +
            "Failed Orders: %d%n" +
            "Remaining Seats: %d%n",
            numberOfThreads, actualSuccessfulOrders, failedOrders.get(), updatedEvent.getRemainingSeats());
    }
    
    @Test
    void testHighConcurrencyScenario() throws InterruptedException {
        // Create event with limited seats
        Event limitedEvent = new Event("Limited Event", 10, 
            LocalDateTime.now().minusHours(1), 
            LocalDateTime.now().plusHours(1));
        limitedEvent = eventRepository.save(limitedEvent);
        
        int numberOfThreads = 500;
        ExecutorService executor = Executors.newFixedThreadPool(50);
        CountDownLatch latch = new CountDownLatch(numberOfThreads);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);
        
        Long eventId = limitedEvent.getId();
        
        IntStream.range(0, numberOfThreads).forEach(i -> {
            executor.submit(() -> {
                try {
                    CreateOrderRequest request = new CreateOrderRequest(
                        eventId, 
                        1, 
                        "high-concurrency-" + i + "-" + Thread.currentThread().getId()
                    );
                    
                    OrderResponse response = orderService.createOrder(request);
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    if (e.getMessage().contains("Not enough seats") || 
                        e.getMessage().contains("Concurrent modification")) {
                        conflictCount.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        });
        
        assertTrue(latch.await(60, TimeUnit.SECONDS), "High concurrency test should complete");
        executor.shutdown();
        
        Event finalEvent = eventRepository.findById(eventId).orElseThrow();
        int totalProcessed = successCount.get() + conflictCount.get();
        
        assertEquals(10, successCount.get(), "Exactly 10 orders should succeed");
        assertEquals(0, finalEvent.getRemainingSeats(), "No seats should remain");
        assertTrue(totalProcessed >= numberOfThreads * 0.8, "Most requests should be processed");
        
        System.out.printf("High Concurrency Test Results:%n" +
            "Total Requests: %d%n" +
            "Successful: %d%n" +
            "Conflicts: %d%n" +
            "Final Remaining Seats: %d%n",
            numberOfThreads, successCount.get(), conflictCount.get(), finalEvent.getRemainingSeats());
    }
}