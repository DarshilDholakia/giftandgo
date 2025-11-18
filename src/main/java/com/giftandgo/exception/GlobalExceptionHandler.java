package com.giftandgo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler to handle all custom exceptions and returns appropriate HTTP status codes.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles FileParsingException - returns 422 Unprocessable Entity.
     */
    @ExceptionHandler(FileParsingException.class)
    public ResponseEntity<Map<String, String>> handleFileParsingException(FileParsingException e) {
        Map<String, String> error = new HashMap<>();
        error.put("error", "File parsing failed");
        error.put("message", e.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .contentType(MediaType.APPLICATION_JSON)
                .body(error);
    }

    /**
     * Handles ValidationException - returns 400 Bad Request.
     */
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(ValidationException e) {
        Map<String, String> error = new HashMap<>();
        error.put("error", "Validation failed");
        error.put("message", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(error);
    }

    /**
     * Handles FileProcessingException - returns 500 Internal Server Error.
     */
    @ExceptionHandler(FileProcessingException.class)
    public ResponseEntity<Map<String, String>> handleFileProcessingException(FileProcessingException e) {
        Map<String, String> error = new HashMap<>();
        error.put("error", "File processing failed");
        error.put("message", e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .body(error);
    }

    /**
     * Handles IpBlockedException - returns 403 Forbidden.
     */
    @ExceptionHandler(IpBlockedException.class)
    public ResponseEntity<Map<String, String>> handleIpBlockedException(IpBlockedException e) {
        Map<String, String> error = new HashMap<>();
        error.put("error", "Access denied");
        error.put("message", e.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .contentType(MediaType.APPLICATION_JSON)
                .body(error);
    }
}

