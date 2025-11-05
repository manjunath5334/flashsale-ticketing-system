package com.devon.flashsale.entity;

/**
 * Enumeration representing the possible states of an order in the flash-sale system.
 */
public enum OrderStatus {
    /** Order has been created and is awaiting confirmation */
    PENDING,
    
    /** Order has been confirmed and payment processed */
    CONFIRMED,
    
    /** Order has been cancelled by the user */
    CANCELLED,
    
    /** Order has expired due to timeout */
    EXPIRED
}