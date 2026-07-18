package com.cse.bugtracker.exception;

/** Thrown when a bug/project/module/employee referenced by ID does not exist. */
public class ResourceNotFoundException extends RuntimeException {
    private final String errorCode;
    public ResourceNotFoundException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    public String getErrorCode() { return errorCode; }
}
