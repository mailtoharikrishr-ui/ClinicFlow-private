package com.cts.exception;

/**
 * Thrown when a requested resource (User, Provider, etc.) is not found
 */
public class ResourceNotFoundException extends CustomException {
    
    public ResourceNotFoundException(String resourceName, Long id) {
        super(String.format("%s not found with ID: %d", resourceName, id), 404);
    }
    
    public ResourceNotFoundException(String message) {
        super(message, 404);
    }
}
