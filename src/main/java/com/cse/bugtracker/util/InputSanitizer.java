package com.cse.bugtracker.util;

import org.owasp.encoder.Encode;

/**
 * Prevents XSS (Cross Site Scripting). Any free-text field a user can
 * type into - title, description, comments, etc. - is run through this
 * before being stored. If someone types <script>alert('x')</script> into
 * a bug title, this converts the angle brackets into harmless HTML
 * entities so it always renders as plain text in the browser, and can
 * never execute as a script when another user views that bug.
 */
public class InputSanitizer {

    public static String sanitize(String input) {
        if (input == null) return null;
        String trimmed = input.trim();
        return Encode.forHtml(trimmed);
    }

    /** Validates a string is non-blank and within a max length. Used for every free-text field. */
    public static String validateAndSanitize(String input, String fieldName, int maxLength, boolean required) {
        if (input == null || input.trim().isEmpty()) {
            if (required) {
                throw new com.cse.bugtracker.exception.ValidationException(
                        "VALIDATION_ERROR", fieldName + " is required and cannot be empty");
            }
            return null;
        }
        String trimmed = input.trim();
        if (trimmed.length() > maxLength) {
            throw new com.cse.bugtracker.exception.ValidationException(
                    "VALIDATION_ERROR", fieldName + " exceeds maximum length of " + maxLength + " characters");
        }
        return sanitize(trimmed);
    }
}
