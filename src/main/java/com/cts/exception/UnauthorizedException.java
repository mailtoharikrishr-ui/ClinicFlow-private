package com.cts.exception;

/**
 * Thrown when user credentials are invalid or account is not approved
 */
public class UnauthorizedException extends CustomException {
    
    public UnauthorizedException(String message) {
        super(message, 401);
    }
}
