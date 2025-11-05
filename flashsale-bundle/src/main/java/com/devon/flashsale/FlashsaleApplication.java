package com.devon.flashsale;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Main application class for the Flash-Sale Ticketing System.
 * 
 * <p>This Spring Boot application provides a high-concurrency ticket booking system
 * designed to handle flash-sale scenarios with guaranteed consistency and no overselling.
 * 
 * <p><strong>Key Features:</strong>
 * <ul>
 *   <li><strong>Optimistic Locking</strong>: Prevents overselling under high concurrency</li>
 *   <li><strong>Idempotent Operations</strong>: Safe retry mechanisms for order creation</li>
 *   <li><strong>Automatic Expiry</strong>: Background cleanup of stale orders</li>
 *   <li><strong>Comprehensive Monitoring</strong>: Health checks and custom metrics</li>
 * </ul>
 * 
 * <p><strong>Architecture:</strong>
 * The application follows a layered architecture with clear separation of concerns:
 * <ul>
 *   <li><strong>Controller Layer</strong>: REST API endpoints with validation</li>
 *   <li><strong>Service Layer</strong>: Business logic and transaction management</li>
 *   <li><strong>Repository Layer</strong>: Data access with JPA/Hibernate</li>
 *   <li><strong>Entity Layer</strong>: Domain models with business rules</li>
 * </ul>
 * 
 * <p><strong>Concurrency Strategy:</strong>
 * Uses optimistic locking with retry logic to achieve high performance while
 * maintaining data consistency under concurrent access patterns.
 * 
 * @author Flash-Sale Team
 * @version 1.0.0
 * @since 2024
 */
@SpringBootApplication
@EnableTransactionManagement // Required for @Transactional and optimistic locking
public class FlashsaleApplication {

	/**
	 * Application entry point.
	 * 
	 * <p>Starts the Spring Boot application with embedded web server
	 * and initializes all configured components including:
	 * <ul>
	 *   <li>Database connection pool</li>
	 *   <li>JPA entity managers</li>
	 *   <li>Scheduled task executors</li>
	 *   <li>Metrics collection</li>
	 * </ul>
	 * 
	 * @param args command line arguments (not used)
	 */
	public static void main(String[] args) {
		SpringApplication.run(FlashsaleApplication.class, args);
	}

}
