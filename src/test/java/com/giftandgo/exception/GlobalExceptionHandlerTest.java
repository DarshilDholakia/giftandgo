package com.giftandgo.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler globalExceptionHandler;

    @BeforeEach
    void setUp() {
        globalExceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    void testHandleFileParsingException_Returns422UnprocessableEntity() {
        // Given
        FileParsingException exception = new FileParsingException("Error parsing line 1: Expected 7 fields, got 5");

        // When
        ResponseEntity<Map<String, String>> response = globalExceptionHandler.handleFileParsingException(exception);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());
        assertEquals(MediaType.APPLICATION_JSON, response.getHeaders().getContentType());

        Map<String, String> body = response.getBody();
        assertNotNull(body);
        assertEquals("File parsing failed", body.get("error"));
        assertEquals("Error parsing line 1: Expected 7 fields, got 5", body.get("message"));
    }

    @Test
    void testHandleFileParsingException_WithCause_Returns422WithMessage() {
        // Given
        Throwable cause = new IllegalArgumentException("Invalid format");
        FileParsingException exception = new FileParsingException("File content is empty", cause);

        // When
        ResponseEntity<Map<String, String>> response = globalExceptionHandler.handleFileParsingException(exception);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());

        Map<String, String> body = response.getBody();
        assertNotNull(body);
        assertEquals("File parsing failed", body.get("error"));
        assertEquals("File content is empty", body.get("message"));
    }

    @Test
    void testHandleValidationException_Returns400BadRequest() {
        // Given
        ValidationException exception = new ValidationException(
                "Validation failed: Record 1: name - Name cannot be blank"
        );

        // When
        ResponseEntity<Map<String, String>> response = globalExceptionHandler.handleValidationException(exception);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(MediaType.APPLICATION_JSON, response.getHeaders().getContentType());

        Map<String, String> body = response.getBody();
        assertNotNull(body);
        assertEquals("Validation failed", body.get("error"));
        assertEquals("Validation failed: Record 1: name - Name cannot be blank", body.get("message"));
    }

    @Test
    void testHandleValidationException_WithMultipleErrors_Returns400WithAllErrors() {
        // Given
        ValidationException exception = new ValidationException(
                "Validation failed: Record 1: name - Name cannot be blank; Record 2: topSpeed - Top speed must be non-negative"
        );

        // When
        ResponseEntity<Map<String, String>> response = globalExceptionHandler.handleValidationException(exception);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        Map<String, String> body = response.getBody();
        assertNotNull(body);
        assertEquals("Validation failed", body.get("error"));
        assertTrue(body.get("message").contains("Name cannot be blank"));
        assertTrue(body.get("message").contains("Top speed must be non-negative"));
    }

    @Test
    void testHandleFileProcessingException_Returns500InternalServerError() {
        // Given
        FileProcessingException exception = new FileProcessingException("Failed to read file content");

        // When
        ResponseEntity<Map<String, String>> response = globalExceptionHandler.handleFileProcessingException(exception);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals(MediaType.APPLICATION_JSON, response.getHeaders().getContentType());

        Map<String, String> body = response.getBody();
        assertNotNull(body);
        assertEquals("File processing failed", body.get("error"));
        assertEquals("Failed to read file content", body.get("message"));
    }

    @Test
    void testHandleFileProcessingException_WithCause_Returns500WithMessage() {
        // Given
        Throwable cause = new IOException("I/O error");
        FileProcessingException exception = new FileProcessingException("Failed to read file content", cause);

        // When
        ResponseEntity<Map<String, String>> response = globalExceptionHandler.handleFileProcessingException(exception);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        Map<String, String> body = response.getBody();
        assertNotNull(body);
        assertEquals("File processing failed", body.get("error"));
        assertEquals("Failed to read file content", body.get("message"));
    }

    @Test
    void testAllExceptionHandlers_ReturnJsonContentType() {
        // Given
        FileParsingException parsingException = new FileParsingException("Parsing error");
        ValidationException validationException = new ValidationException("Validation error");
        FileProcessingException processingException = new FileProcessingException("Processing error");

        // When
        ResponseEntity<Map<String, String>> parsingResponse = globalExceptionHandler.handleFileParsingException(parsingException);
        ResponseEntity<Map<String, String>> validationResponse = globalExceptionHandler.handleValidationException(validationException);
        ResponseEntity<Map<String, String>> processingResponse = globalExceptionHandler.handleFileProcessingException(processingException);

        // Then
        assertEquals(MediaType.APPLICATION_JSON, parsingResponse.getHeaders().getContentType());
        assertEquals(MediaType.APPLICATION_JSON, validationResponse.getHeaders().getContentType());
        assertEquals(MediaType.APPLICATION_JSON, processingResponse.getHeaders().getContentType());
    }

    @Test
    void testAllExceptionHandlers_ReturnErrorAndMessageFields() {
        // Given
        FileParsingException parsingException = new FileParsingException("Parsing error");
        ValidationException validationException = new ValidationException("Validation error");
        FileProcessingException processingException = new FileProcessingException("Processing error");

        // When
        ResponseEntity<Map<String, String>> parsingResponse = globalExceptionHandler.handleFileParsingException(parsingException);
        ResponseEntity<Map<String, String>> validationResponse = globalExceptionHandler.handleValidationException(validationException);
        ResponseEntity<Map<String, String>> processingResponse = globalExceptionHandler.handleFileProcessingException(processingException);

        // Then
        assertTrue(parsingResponse.getBody().containsKey("error"));
        assertTrue(parsingResponse.getBody().containsKey("message"));
        assertTrue(validationResponse.getBody().containsKey("error"));
        assertTrue(validationResponse.getBody().containsKey("message"));
        assertTrue(processingResponse.getBody().containsKey("error"));
        assertTrue(processingResponse.getBody().containsKey("message"));
    }
}

