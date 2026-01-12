package com.voyageconnect.common.exception;

/**
 * Generic booking exception for business-level failures.
 */
public class BookingException extends RuntimeException {
    public BookingException(String message) {
        super(message);
    }

    public BookingException(String message, Throwable cause) {
        super(message, cause);
    }
}