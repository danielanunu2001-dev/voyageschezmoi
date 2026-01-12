package com.voyageconnect.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when seats/rooms are insufficient to complete a reservation.
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class InsufficientAvailabilityException extends RuntimeException {
    public InsufficientAvailabilityException(String message) {
        super(message);
    }
}