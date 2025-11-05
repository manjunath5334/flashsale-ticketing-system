package com.devon.flashsale.repository;

import com.devon.flashsale.entity.Order;
import com.devon.flashsale.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Order entity operations.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    /**
     * Finds an order by its idempotency key.
     *
     * @param idempotencyKey the unique idempotency key
     * @return Optional containing the order if found
     */
    Optional<Order> findByIdempotencyKey(String idempotencyKey);
    
    /**
     * Finds orders that have expired based on status and current time.
     *
     * @param status the order status to filter by
     * @param now the current timestamp
     * @return list of expired orders
     */
    @Query("SELECT o FROM Order o WHERE o.status = :status AND o.expiresAt < :now")
    List<Order> findExpiredOrders(@Param("status") OrderStatus status, @Param("now") LocalDateTime now);
    
    /**
     * Finds orders by event ID and status.
     *
     * @param eventId the event ID
     * @param status the order status
     * @return list of matching orders
     */
    List<Order> findByEventIdAndStatus(Long eventId, OrderStatus status);
}