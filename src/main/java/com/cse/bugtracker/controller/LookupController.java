package com.cse.bugtracker.controller;

import com.cse.bugtracker.dto.ApiResponse;
import com.cse.bugtracker.entity.BugModule;
import com.cse.bugtracker.entity.Employee;
import com.cse.bugtracker.entity.Project;
import com.cse.bugtracker.security.SessionService;
import com.cse.bugtracker.security.SessionUser;
import com.cse.bugtracker.service.LookupService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bug_tracker/api")
public class LookupController {

    @Autowired private LookupService lookupService;
    @Autowired private SessionService sessionService;

    // GET /bug_tracker/api/projects
    @GetMapping("/projects")
    public ResponseEntity<ApiResponse<List<Project>>> getProjects(HttpServletRequest httpRequest) {
        sessionService.getCurrentUser(httpRequest); // still requires a valid session
        return ResponseEntity.ok(ApiResponse.ok(lookupService.getAllProjects()));
    }

    // GET /bug_tracker/api/projects/{project_id}/modules
    @GetMapping("/projects/{projectId}/modules")
    public ResponseEntity<ApiResponse<List<BugModule>>> getModules(
            HttpServletRequest httpRequest, @PathVariable String projectId) {
        sessionService.getCurrentUser(httpRequest);
        return ResponseEntity.ok(ApiResponse.ok(lookupService.getModulesByProject(projectId)));
    }

    // GET /bug_tracker/api/resources/developers
    @GetMapping("/resources/developers")
    public ResponseEntity<ApiResponse<List<Employee>>> getDevelopers(HttpServletRequest httpRequest) {
        sessionService.getCurrentUser(httpRequest);
        return ResponseEntity.ok(ApiResponse.ok(lookupService.getDevelopers()));
    }

    // GET /bug_tracker/api/session/me
    @GetMapping("/session/me")
    public ResponseEntity<ApiResponse<SessionUser>> getCurrentUser(HttpServletRequest httpRequest) {
        SessionUser user = sessionService.getCurrentUser(httpRequest);
        return ResponseEntity.ok(ApiResponse.ok(user));
    }
}
