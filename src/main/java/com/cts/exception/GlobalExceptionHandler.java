package com.cts.exception;


import jakarta.validation.ConstraintViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.transaction.TransactionSystemException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. Handles errors from @Valid in Controller (Standard API validation)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(err -> 
            errors.put(err.getField(), err.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }

    // 2. Handles errors from JPA/Hibernate (Manual persist/save calls)
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, String>> handleConstraint(ConstraintViolationException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getConstraintViolations().forEach(violation -> {
            String fieldName = violation.getPropertyPath().toString();
            // Extracts only the field name (e.g., 'password')
            fieldName = fieldName.substring(fieldName.lastIndexOf('.') + 1);
            errors.put(fieldName, violation.getMessage());
        });
        return ResponseEntity.badRequest().body(errors);
    }

    // 3. Handles errors during Transaction Commit (Crucial for Approve/Reject logic)
    @ExceptionHandler(TransactionSystemException.class)
    public ResponseEntity<Map<String, String>> handleTransactionException(TransactionSystemException ex) {
        // We "dig" into the exception to find the root cause
        Throwable cause = ex.getRootCause();

        // If the cause is a validation error, we reuse our existing handler logic
        if (cause instanceof ConstraintViolationException) {
            return handleConstraint((ConstraintViolationException) cause);
        }

        // Generic fallback if it's a different kind of transaction error
        Map<String, String> errors = new HashMap<>();
        errors.put("error", "Database transaction failed: " + ex.getMessage());
        return ResponseEntity.badRequest().body(errors);
    }
}


