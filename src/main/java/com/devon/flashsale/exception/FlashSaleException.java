package com.devon.flashsale.exception;

/**
 * Custom exception for flash-sale business logic errors.
 */
public class FlashSaleException extends RuntimeException {
    private final int statusCode;
    
    /**
     * Constructs a new FlashSaleException with the specified message and status code.
     *
     * @param message the error message
     * @param statusCode the HTTP status code
     */
    public FlashSaleException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }
    
    /**
     * Gets the HTTP status code for this exception.
     *
     * @return the HTTP status code
     */
    public int getStatusCode() {
        return statusCode;
    }
    
    /**
     * Creates a bad request exception (400).
     *
     * @param message the error message
     * @return FlashSaleException with 400 status code
     */
    public static FlashSaleException badRequest(String message) {
        return new FlashSaleException(message, 400);
    }
    
    /**
     * Creates a conflict exception (409).
     *
     * @param message the error message
     * @return FlashSaleException with 409 status code
     */
    public static FlashSaleException conflict(String message) {
        return new FlashSaleException(message, 409);
    }
    
    /**
     * Creates an unprocessable entity exception (422).
     *
     * @param message the error message
     * @return FlashSaleException with 422 status code
     */
    public static FlashSaleException unprocessableEntity(String message) {
        return new FlashSaleException(message, 422);
    }
    
    /**
     * Creates a too many requests exception (429).
     *
     * @param message the error message
     * @return FlashSaleException with 429 status code
     */
    public static FlashSaleException tooManyRequests(String message) {
        return new FlashSaleException(message, 429);
    }
}