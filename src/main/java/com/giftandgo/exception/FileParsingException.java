package com.giftandgo.exception;

/**
 * Exception thrown when file parsing fails.
 * Results in HTTP 422 Unprocessable Entity.
 */
public class FileParsingException extends RuntimeException {

    public FileParsingException(String message) {
        super(message);
    }

    public FileParsingException(String message, Throwable cause) {
        super(message, cause);
    }
}

