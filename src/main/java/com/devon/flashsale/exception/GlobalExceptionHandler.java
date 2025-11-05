package com.devon.flashsale.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for the flash-sale application.
 * 
 * <p>This class provides centralized exception handling across all controllers,
 * ensuring consistent error responses and proper HTTP status codes. It handles
 * both business exceptions and technical exceptions that may occur during request processing.
 * 
 * <p><strong>Exception Categories:</strong>
 * <ul>
 *   <li><strong>Business Exceptions</strong>: FlashSaleException with specific error codes</li>
 *   <li><strong>Validation Exceptions</strong>: Bean validation failures</li>
 *   <li><strong>Concurrency Exceptions</strong>: Optimistic locking failures</li>
 *   <li><strong>System Exceptions</strong>: Unexpected runtime errors</li>
 * </ul>
 * 
 * <p><strong>Response Format:</strong>
 * All error responses follow a consistent JSON structure with error message,
 * timestamp, and appropriate HTTP status codes for client handling.
 * 
 * @author Flash-Sale Team
 * @since 1.0.0
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    /**
     * Handles business logic exceptions from the flash-sale system.
     * 
     * <p>These exceptions represent expected business rule violations such as:
     * <ul>
     *   <li>Event not found (400)</li>
     *   <li>Insufficient seats (409)</li>
     *   <li>Event not active (422)</li>
     *   <li>Invalid order state transitions (422)</li>
     * </ul>
     * 
     * @param ex the business exception
     * @return error response with appropriate HTTP status
     */
    @ExceptionHandler(FlashSaleException.class)
    public ResponseEntity<Map<String, Object>> handleFlashSaleException(FlashSaleException ex) {
        logger.error("FlashSale exception: {}", ex.getMessage());
        
        Map<String, Object> response = new HashMap<>();
        response.put("error", ex.getMessage());
        response.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.status(ex.getStatusCode()).body(response);
    }
    
    /**
     * Handles Bean Validation exceptions for request body validation failures.
     * 
     * <p>This handler processes validation errors from @Valid annotations on controller
     * method parameters. It extracts field-level validation errors and returns them
     * in a structured format for client-side error handling.
     * 
     * <p><strong>Common Validation Errors:</strong>
     * <ul>
     *   <li>Missing required fields (@NotNull, @NotBlank)</li>
     *   <li>Invalid field values (@Min, @Max, @Size)</li>
     *   <li>Format violations (@Email, @Pattern)</li>
     * </ul>
     * 
     * @param ex the validation exception containing field errors
     * @return 400 Bad Request with detailed field error information
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException ex) {
        // Extract field-level validation errors
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        // Build structured error response
        Map<String, Object> response = new HashMap<>();
        response.put("errors", errors);
        response.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
    
    /**
     * Handles optimistic locking failures that escape the service layer retry logic.
     * 
     * <p>This handler catches {@link ObjectOptimisticLockingFailureException} that occur
     * when the maximum retry attempts are exceeded in high-concurrency scenarios.
     * 
     * <p><strong>When This Occurs:</strong>
     * <ul>
     *   <li>Extremely high concurrent access to the same event</li>
     *   <li>Multiple threads repeatedly modifying the same entity</li>
     *   <li>Service layer retry limit exceeded</li>
     * </ul>
     * 
     * <p><strong>Client Handling:</strong>
     * Clients should implement exponential backoff and retry the request.
     * This is a temporary condition that typically resolves quickly.
     * 
     * @param ex the optimistic locking exception
     * @return 409 Conflict with retry instruction
     */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<Map<String, Object>> handleOptimisticLockException(ObjectOptimisticLockingFailureException ex) {
        logger.warn("Optimistic lock failure: {}", ex.getMessage());
        
        Map<String, Object> response = new HashMap<>();
        response.put("error", "Concurrent modification detected. Please retry.");
        response.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }
    
    /**
     * Handles unexpected system exceptions that are not caught by specific handlers.
     * 
     * <p>This is the fallback handler for any unhandled exceptions that occur during
     * request processing. It ensures that clients always receive a proper HTTP response
     * rather than connection errors or timeouts.
     * 
     * <p><strong>Security Consideration:</strong>
     * The actual exception details are logged server-side but not exposed to clients
     * to prevent information leakage that could be exploited by attackers.
     * 
     * <p><strong>Monitoring:</strong>
     * These exceptions should be monitored closely as they indicate unexpected
     * system behavior that may require investigation.
     * 
     * @param ex the unexpected exception
     * @return 500 Internal Server Error with generic message
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        // Log full exception details for debugging (server-side only)
        logger.error("Unexpected error", ex);
        
        // Return generic error message to client (security best practice)
        Map<String, Object> response = new HashMap<>();
        response.put("error", "Internal server error");
        response.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}