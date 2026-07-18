package com.cse.bugtracker.exception;

/**
 * Thrown whenever a logged-in, valid user tries to do something their
 * role does not permit - e.g. a developer trying to create a bug, or a
 * tester other than the original reporter trying to edit someone else's
 * bug. This is the exception that directly stops "unintended user flow"
 * scenarios at the API boundary, regardless of what the frontend allowed
 * the user to click.
 */
public class ForbiddenException extends RuntimeException {
    private final String errorCode;
    public ForbiddenException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    public String getErrorCode() { return errorCode; }
}
