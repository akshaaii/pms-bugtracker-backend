package com.cse.bugtracker.security;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Represents the currently logged-in user, resolved from the session on
 * every single request by SessionService below. Every controller method
 * gets this injected and uses it - we NEVER trust a userId/role sent in
 * the request body, because that would let anyone impersonate anyone
 * else just by editing the JSON payload.
 */
@Data
@AllArgsConstructor
public class SessionUser {
    private String employeeId;
    private String fullName;
    private String role; // "QA Lead" or "Sr. Developer"
}
