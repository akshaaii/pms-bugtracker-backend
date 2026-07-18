package com.cse.bugtracker.controller;

import com.cse.bugtracker.dto.ApiResponse;
import com.cse.bugtracker.dto.DemoLoginRequest;
import com.cse.bugtracker.entity.Employee;
import com.cse.bugtracker.exception.ValidationException;
import com.cse.bugtracker.repository.EmployeeRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Temporary demo-only login - not for production use.
 *
 * This exists purely so the React demo's login screen (username/password =
 * "tester"/"tester" or "developer"/"developer") has something real to call,
 * since the org's actual SSO/session mechanism hasn't been defined yet.
 *
 * All it does is set the same session attribute that SessionService reads
 * on every other request (LOGGED_IN_EMPLOYEE_ID). Once the ERP team defines
 * the real session contract, this whole controller gets deleted and nothing
 * else in the app needs to change - every other endpoint already reads
 * identity through SessionService, not from here.
 *
 * The hardcoded username->employeeId map below mirrors the two demo users
 * already seeded in the DB. This intentionally does NOT check a real
 * password hash - it's a demo convenience, not real auth.
 */
@RestController
@RequestMapping("/bug_tracker/api/demo-auth")
public class DemoAuthController {

    @Autowired private EmployeeRepository employeeRepository;

    private static final Map<String, String> DEMO_USERS = Map.of(
            "tester", "EMP-101",
            "developer", "EMP-102"
    );

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, String>>> login(
            @Valid @RequestBody DemoLoginRequest request,
            HttpServletRequest httpRequest) {

        String username = request.getUsername().toLowerCase().trim();

        // Demo-only rule mirroring the frontend: password must equal username
        if (!DEMO_USERS.containsKey(username) || !request.getPassword().equals(username)) {
            throw new ValidationException("UNAUTHORIZED", "Invalid username or password");
        }

        String employeeId = DEMO_USERS.get(username);
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ValidationException("UNAUTHORIZED", "Demo user not found in database"));

        HttpSession session = httpRequest.getSession(true);
        session.setAttribute("LOGGED_IN_EMPLOYEE_ID", employee.getEmployeeId());

        return ResponseEntity.ok(ApiResponse.ok(Map.of(
                "employeeId", employee.getEmployeeId(),
                "fullName", employee.getFullName(),
                "role", employee.getRole()
        ), "Logged in successfully (DEMO MODE)."));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.ok(ApiResponse.ok(null, "Logged out successfully."));
    }
}
