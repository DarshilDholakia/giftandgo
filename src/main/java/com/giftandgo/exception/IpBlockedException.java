package com.giftandgo.exception;

/**
 * Exception thrown when an IP address is blocked.
 * Results in HTTP 403 Forbidden.
 */
public class IpBlockedException extends RuntimeException {

    public IpBlockedException(String message) {
        super(message);
    }

    public IpBlockedException(String message, Throwable cause) {
        super(message, cause);
    }
}

