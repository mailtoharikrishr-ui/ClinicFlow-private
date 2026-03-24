package com.cts.exception;

/**
 * Thrown when attempting to create a duplicate resource (e.g., user with existing email)
 */
public class DuplicateResourceException extends CustomException {
    
    public DuplicateResourceException(String resourceName, String fieldName, String fieldValue) {
        super(String.format("%s with %s '%s' already exists", resourceName, fieldName, fieldValue), 409);
    }
    
    public DuplicateResourceException(String message) {
        super(message, 409);
    }
}
