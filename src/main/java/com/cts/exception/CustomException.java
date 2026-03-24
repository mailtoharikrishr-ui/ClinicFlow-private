package com.cts.exception;

/**
 * Thrown when a requested resource is not found
 */
public class CustomException extends RuntimeException {
    
    private final int statusCode;
    
    public CustomException(String message) {
        super(message);
        this.statusCode = 400;
    }
    
    public CustomException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }
    
    public CustomException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 400;
    }
    
    public CustomException(String message, int statusCode, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
    }
    
    public int getStatusCode() {
        return statusCode;
    }
}

