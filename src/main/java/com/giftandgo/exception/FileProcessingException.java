package com.giftandgo.exception;

/**
 * Exception thrown when file processing fails.
 * Results in HTTP 500 Internal Server Error.
 */
public class FileProcessingException extends RuntimeException {

    public FileProcessingException(String message) {
        super(message);
    }

    public FileProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}

