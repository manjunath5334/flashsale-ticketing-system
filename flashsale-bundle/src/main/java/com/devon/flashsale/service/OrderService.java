package com.devon.flashsale.service;

import com.devon.flashsale.dto.CreateOrderRequest;
import com.devon.flashsale.dto.OrderResponse;
import com.devon.flashsale.entity.Event;
import com.devon.flashsale.entity.Order;
import com.devon.flashsale.entity.OrderStatus;
import com.devon.flashsale.exception.FlashSaleException;
import com.devon.flashsale.repository.EventRepository;
import com.devon.flashsale.repository.OrderRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for flash-sale order operations with optimistic locking and retry logic.
 */
@Service
public class OrderService {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
    
    private static final int MAX_RETRY_ATTEMPTS = 3;
    
    private final OrderRepository orderRepository;
    private final EventRepository eventRepository;
    private final Counter ordersCreatedCounter;
    private final Counter optimisticLockRetriesCounter;
    
    @Value("${flashsale.order.expiry-minutes:10}")
    private int orderExpiryMinutes;
    
    /**
     * Constructs a new OrderService with the specified repositories and meter registry.
     *
     * @param orderRepository the repository for order operations
     * @param eventRepository the repository for event operations
     * @param meterRegistry the registry for application metrics
     */
    public OrderService(OrderRepository orderRepository, EventRepository eventRepository, MeterRegistry meterRegistry) {
        this.orderRepository = orderRepository;
        this.eventRepository = eventRepository;
        this.ordersCreatedCounter = Counter.builder("orders.created")
            .description("Number of orders created")
            .register(meterRegistry);
        this.optimisticLockRetriesCounter = Counter.builder("optimistic.lock.retries")
            .description("Number of optimistic lock retries")
            .register(meterRegistry);
    }
    

    /**
     * Creates a new order with idempotency and concurrency safety.
     *
     * @param request the order creation request containing event ID, quantity, and idempotency key
     * @return the created or existing order response
     * @throws FlashSaleException if the event is not found, not active, or has insufficient seats
     */
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        // Set correlation ID for distributed tracing and logging
        MDC.put("correlationId", request.getIdempotencyKey());
        
        try {
            Optional<Order> existingOrder = orderRepository.findByIdempotencyKey(request.getIdempotencyKey());
            if (existingOrder.isPresent()) {
                logger.info("Returning existing order for idempotency key: {}", request.getIdempotencyKey());
                return new OrderResponse(existingOrder.get());
            }
            
            return createOrderWithRetry(request, 0);
        } finally {
            MDC.clear();
        }
    }
    

    /**
     * Internal method that handles order creation with retry logic for optimistic lock failures.
     *
     * @param request the order creation request
     * @param attempt current retry attempt number (0-based)
     * @return the created order response
     * @throws FlashSaleException if business validations fail or max retries exceeded
     */
    private OrderResponse createOrderWithRetry(CreateOrderRequest request, int attempt) {
        try {
            Event event = eventRepository.findByIdWithLock(request.getEventId())
                .orElseThrow(() -> FlashSaleException.badRequest("Event not found"));
            
            if (!event.isActive()) {
                throw FlashSaleException.unprocessableEntity("Event is not active");
            }
            
            if (!event.hasAvailableSeats(request.getQuantity())) {
                throw FlashSaleException.conflict("Not enough seats available");
            }
            
            event.reserveSeats(request.getQuantity());
            eventRepository.save(event);
            
            Order order = new Order(request.getEventId(), request.getQuantity(), 
                request.getIdempotencyKey(), orderExpiryMinutes);
            
            try {
                order = orderRepository.save(order);
                ordersCreatedCounter.increment();
                logger.info("Order created successfully: {}", order.getId());
                return new OrderResponse(order);
            } catch (DataIntegrityViolationException ex) {
                Optional<Order> existingOrder = orderRepository.findByIdempotencyKey(request.getIdempotencyKey());
                if (existingOrder.isPresent()) {
                    logger.info("Concurrent order creation detected, returning existing order");
                    return new OrderResponse(existingOrder.get());
                }
                throw ex;
            }
            
        } catch (ObjectOptimisticLockingFailureException ex) {
            if (attempt < MAX_RETRY_ATTEMPTS) {
                optimisticLockRetriesCounter.increment();
                logger.warn("Optimistic lock failure, retrying attempt {}/{}", attempt + 1, MAX_RETRY_ATTEMPTS);
                return createOrderWithRetry(request, attempt + 1);
            }
            throw FlashSaleException.conflict("Unable to process order due to high concurrency. Please retry.");
        }
    }
    
    /**
     * Confirms a pending order.
     *
     * @param orderId the ID of the order to confirm
     * @return the confirmed order response
     * @throws FlashSaleException if the order is not found or cannot be confirmed
     */
    @Transactional
    public OrderResponse confirmOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> FlashSaleException.badRequest("Order not found"));
        
        MDC.put("correlationId", order.getIdempotencyKey());
        
        try {
            if (!order.canBeConfirmed()) {
                throw FlashSaleException.unprocessableEntity("Order cannot be confirmed in current state: " + order.getStatus());
            }
            
            order.confirm();
            order = orderRepository.save(order);
            logger.info("Order confirmed: {}", orderId);
            return new OrderResponse(order);
        } finally {
            MDC.clear();
        }
    }
    
    /**
     * Cancels an existing order and releases reserved seats.
     *
     * @param orderId the ID of the order to cancel
     * @return the cancelled order response
     * @throws FlashSaleException if the order is not found or cannot be cancelled
     */
    @Transactional
    public OrderResponse cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> FlashSaleException.badRequest("Order not found"));
        
        MDC.put("correlationId", order.getIdempotencyKey());
        
        try {
            if (!order.canBeCancelled()) {
                throw FlashSaleException.unprocessableEntity("Order cannot be cancelled in current state: " + order.getStatus());
            }
            
            Event event = eventRepository.findByIdWithLock(order.getEventId())
                .orElseThrow(() -> FlashSaleException.badRequest("Event not found"));
            
            event.releaseSeats(order.getQuantity());
            eventRepository.save(event);
            
            order.cancel();
            order = orderRepository.save(order);
            logger.info("Order cancelled: {}", orderId);
            return new OrderResponse(order);
        } finally {
            MDC.clear();
        }
    }
    

    /**
     * Expires pending orders that have exceeded their timeout and releases reserved seats.
     * This method is called by the scheduled task to clean up stale orders.
     */
    @Transactional
    public void expireOrders() {
        List<Order> expiredOrders = orderRepository.findExpiredOrders(OrderStatus.PENDING, LocalDateTime.now());
        logger.debug("Found {} expired orders to process", expiredOrders.size());
        
        for (Order order : expiredOrders) {
            try {
                Event event = eventRepository.findByIdWithLock(order.getEventId()).orElse(null);
                if (event != null) {
                    event.releaseSeats(order.getQuantity());
                    eventRepository.save(event);
                } else {
                    logger.warn("Event {} not found when expiring order {}", order.getEventId(), order.getId());
                }
                
                order.expire();
                orderRepository.save(order);
                logger.info("Order expired: {}", order.getId());
                
            } catch (Exception ex) {
                logger.error("Failed to expire order: {}", order.getId(), ex);
            }
        }
        
        if (!expiredOrders.isEmpty()) {
            logger.info("Completed expiry processing for {} orders", expiredOrders.size());
        }
    }
}