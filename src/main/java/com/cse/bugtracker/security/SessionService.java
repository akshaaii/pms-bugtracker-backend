package com.cse.bugtracker.security;

import com.cse.bugtracker.entity.Employee;
import com.cse.bugtracker.exception.ValidationException;
import com.cse.bugtracker.repository.EmployeeRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Resolves the logged-in user's identity and role from the HTTP session
 * for every request. This is intentionally the ONLY source of truth for
 * "who is making this request" - the org-level ERP/SSO is expected to
 * populate it (the exact session attribute key and mechanism are still
 * to be finalized with that team). Controllers never read
 * employeeId/role from query params or request body.
 *
 * The actual session attribute name ("LOGGED_IN_EMPLOYEE_ID") is a
 * placeholder - replace with whatever the ERP's auth layer actually sets
 * once that's defined. The architectural point - resolve identity
 * server-side from the session, never trust client-supplied identity -
 * stays the same regardless.
 */
@Service
public class SessionService {

    @Autowired
    private EmployeeRepository employeeRepository;

    public SessionUser getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            throw new ValidationException("UNAUTHORIZED", "Session is invalid or expired");
        }

        String employeeId = (String) session.getAttribute("LOGGED_IN_EMPLOYEE_ID");
        if (employeeId == null) {
            throw new ValidationException("UNAUTHORIZED", "Session is invalid or expired");
        }

        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ValidationException("UNAUTHORIZED", "Session user no longer exists"));

        return new SessionUser(emp.getEmployeeId(), emp.getFullName(), emp.getRole());
    }

    public boolean isTester(SessionUser user) {
        return "QA Lead".equals(user.getRole());
    }

    public boolean isDeveloper(SessionUser user) {
        return "Sr. Developer".equals(user.getRole());
    }
}
