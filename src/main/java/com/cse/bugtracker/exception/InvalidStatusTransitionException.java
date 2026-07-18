package com.cse.bugtracker.exception;

/** Thrown when a status change would skip required workflow steps, e.g. OPEN -> CLOSED directly. */
public class InvalidStatusTransitionException extends RuntimeException {
    public InvalidStatusTransitionException(String message) {
        super(message);
    }
}
