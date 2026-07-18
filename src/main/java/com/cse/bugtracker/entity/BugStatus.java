package com.cse.bugtracker.entity;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Central definition of every valid bug status, who is allowed to set it,
 * and which transitions are legal from which starting status.
 *
 * WHY THIS CLASS EXISTS:
 * Without this, nothing stops someone from calling the API directly and
 * jumping a bug straight from OPEN to CLOSED, or a developer marking a
 * bug CLOSED when only a tester/PM should be able to. This class is the
 * single source of truth the service layer checks against on every
 * status-change request - it is what makes "unintended user flow" type
 * bugs impossible at the API level, not just hidden in the UI.
 */
public class BugStatus {

    public static final String OPEN = "OPEN";
    public static final String ASSIGNED = "ASSIGNED";
    public static final String IN_PROGRESS = "IN PROGRESS";
    public static final String READY_FOR_TESTING = "READY FOR TESTING";
    public static final String TESTING = "TESTING";
    public static final String RESOLVED = "RESOLVED";
    public static final String CLOSED = "CLOSED";
    public static final String REOPENED = "REOPENED";
    public static final String DEFERRED = "DEFERRED";
    public static final String REJECTED_INVALID = "REJECTED/INVALID";
    public static final String DUPLICATE_ALREADY_FIXED = "DUPLICATE/ALREADY FIXED";

    public static final List<String> ALL_STATUSES = Arrays.asList(
            OPEN, ASSIGNED, IN_PROGRESS, READY_FOR_TESTING, TESTING,
            RESOLVED, CLOSED, REOPENED, DEFERRED, REJECTED_INVALID, DUPLICATE_ALREADY_FIXED
    );

    // Which statuses a QA Lead (tester) is allowed to set
    public static final List<String> TESTER_ALLOWED_STATUSES = Arrays.asList(
            OPEN, ASSIGNED, TESTING, RESOLVED, REOPENED, DEFERRED, CLOSED
    );

    // Which statuses a Sr. Developer is allowed to set
    public static final List<String> DEVELOPER_ALLOWED_STATUSES = Arrays.asList(
            IN_PROGRESS, READY_FOR_TESTING, REJECTED_INVALID, DUPLICATE_ALREADY_FIXED
    );

    // Valid "from -> to" transitions. Anything not listed here is rejected.
    // This is what stops OPEN -> CLOSED in one jump.
    public static final Map<String, List<String>> VALID_TRANSITIONS = Map.ofEntries(
            Map.entry(OPEN, Arrays.asList(ASSIGNED, REJECTED_INVALID, DUPLICATE_ALREADY_FIXED)),
            Map.entry(ASSIGNED, Arrays.asList(IN_PROGRESS, DEFERRED, REJECTED_INVALID, DUPLICATE_ALREADY_FIXED)),
            Map.entry(IN_PROGRESS, Arrays.asList(READY_FOR_TESTING, DEFERRED, REJECTED_INVALID, DUPLICATE_ALREADY_FIXED)),
            Map.entry(READY_FOR_TESTING, Arrays.asList(TESTING)),
            Map.entry(TESTING, Arrays.asList(RESOLVED, REOPENED)),
            Map.entry(RESOLVED, Arrays.asList(CLOSED, REOPENED)),
            Map.entry(REOPENED, Arrays.asList(ASSIGNED, IN_PROGRESS)),
            Map.entry(DEFERRED, Arrays.asList(ASSIGNED, IN_PROGRESS)),
            // Terminal-ish statuses - generally no forward transition,
            // but allow re-opening a wrongly rejected/duplicate bug back to OPEN
            Map.entry(REJECTED_INVALID, Arrays.asList(OPEN)),
            Map.entry(DUPLICATE_ALREADY_FIXED, Arrays.asList(OPEN)),
            Map.entry(CLOSED, Arrays.asList())
    );

    public static boolean isValidStatus(String status) {
        return status != null && ALL_STATUSES.contains(status);
    }

    public static boolean isValidTransition(String fromStatus, String toStatus) {
        if (!isValidStatus(fromStatus) || !isValidStatus(toStatus)) return false;
        List<String> allowedNext = VALID_TRANSITIONS.getOrDefault(fromStatus, Arrays.asList());
        return allowedNext.contains(toStatus);
    }

    public static boolean isAllowedForRole(String status, String role) {
        if ("QA Lead".equals(role)) return TESTER_ALLOWED_STATUSES.contains(status);
        if ("Sr. Developer".equals(role)) return DEVELOPER_ALLOWED_STATUSES.contains(status);
        return false;
    }
}
