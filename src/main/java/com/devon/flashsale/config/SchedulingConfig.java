package com.devon.flashsale.config;

import com.devon.flashsale.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * Configuration class for scheduled tasks in the flash-sale system.
 * 
 * <p>This configuration enables Spring's scheduling capabilities and defines
 * background tasks that run periodically to maintain system consistency.
 * 
 * <p>Key responsibilities:
 * <ul>
 *   <li>Automatic expiry of pending orders that exceed timeout</li>
 *   <li>Release of reserved seats from expired orders</li>
 *   <li>Cleanup of stale data to prevent resource leaks</li>
 * </ul>
 * 
 * @author Flash-Sale Team
 * @since 1.0.0
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(SchedulingConfig.class);
    
    /** Service responsible for order lifecycle management */
    private final OrderService orderService;
    
    /**
     * Constructor injection for OrderService dependency.
     * 
     * @param orderService the service handling order operations
     */
    public SchedulingConfig(OrderService orderService) {
        this.orderService = orderService;
    }
    
    /**
     * Scheduled task to expire pending orders that have exceeded their timeout.
     * 
     * <p>This task runs every minute to:
     * <ul>
     *   <li>Find orders in PENDING state that have passed their expiry time</li>
     *   <li>Change their status to EXPIRED</li>
     *   <li>Release reserved seats back to the event inventory</li>
     * </ul>
     * 
     * <p>The task is designed to be idempotent and safe for concurrent execution.
     * Any exceptions are logged but don't stop the scheduler from running future tasks.
     * 
     * @see OrderService#expireOrders()
     */
    @Scheduled(fixedRate = 60000) // Run every minute (60,000 milliseconds)
    public void expireOrders() {
        try {
            logger.debug("Starting scheduled order expiry task");
            orderService.expireOrders();
            logger.debug("Completed scheduled order expiry task");
        } catch (Exception ex) {
            // Log error but don't propagate to avoid stopping the scheduler
            logger.error("Error during order expiry task execution", ex);
        }
    }
}