package com.cse.bugtracker.exception;

/** Thrown when request data fails validation (missing/invalid fields). */
public class ValidationException extends RuntimeException {
    private final String errorCode;
    public ValidationException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    public String getErrorCode() { return errorCode; }
}
