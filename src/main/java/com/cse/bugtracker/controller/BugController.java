package com.cse.bugtracker.controller;

import com.cse.bugtracker.dto.*;
import com.cse.bugtracker.security.SessionService;
import com.cse.bugtracker.security.SessionUser;
import com.cse.bugtracker.service.BugService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Base path matches the spec: /bug_tracker/api/...
 * Every method resolves the session user FIRST, before doing anything else -
 * this guarantees we never process a request from an unauthenticated caller,
 * and never trust any role/identity claim coming from the request body itself.
 */
@RestController
@RequestMapping("/bug_tracker/api/bugs")
public class BugController {

    @Autowired private BugService bugService;
    @Autowired private SessionService sessionService;

    // GET /bug_tracker/api/bugs
    @GetMapping
    public ResponseEntity<ApiResponse<Page<BugSummaryResponse>>> getAllBugs(
            HttpServletRequest httpRequest,
            @RequestParam(required = false) String projectId,
            @RequestParam(required = false) String moduleId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) String assignedTo,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        SessionUser user = sessionService.getCurrentUser(httpRequest);
        Page<BugSummaryResponse> bugs = bugService.getAllBugs(
                user, projectId, moduleId, status, priority, severity, assignedTo, search, page, size);
        return ResponseEntity.ok(ApiResponse.ok(bugs));
    }

    // GET /bug_tracker/api/bugs/{bug_id}
    @GetMapping("/{bugId}")
    public ResponseEntity<ApiResponse<BugResponse>> getBugById(
            HttpServletRequest httpRequest, @PathVariable String bugId) {
        SessionUser user = sessionService.getCurrentUser(httpRequest);
        BugResponse bug = bugService.getBugById(user, bugId);
        return ResponseEntity.ok(ApiResponse.ok(bug));
    }

    // POST /bug_tracker/api/bugs
    @PostMapping
    public ResponseEntity<ApiResponse<BugResponse>> createBug(
            HttpServletRequest httpRequest, @Valid @RequestBody CreateBugRequest request) {
        SessionUser user = sessionService.getCurrentUser(httpRequest);
        BugResponse created = bugService.createBug(user, request);
        return ResponseEntity.ok(ApiResponse.ok(created, "Bug created successfully."));
    }

    // PUT /bug_tracker/api/bugs/{bug_id}
    @PutMapping("/{bugId}")
    public ResponseEntity<ApiResponse<BugResponse>> updateBug(
            HttpServletRequest httpRequest, @PathVariable String bugId,
            @Valid @RequestBody UpdateBugRequest request) {
        SessionUser user = sessionService.getCurrentUser(httpRequest);
        BugResponse updated = bugService.updateBug(user, bugId, request);
        return ResponseEntity.ok(ApiResponse.ok(updated, "Bug updated successfully."));
    }

    // PATCH /bug_tracker/api/bugs/{bug_id}/status
    @PatchMapping("/{bugId}/status")
    public ResponseEntity<ApiResponse<BugResponse>> updateStatus(
            HttpServletRequest httpRequest, @PathVariable String bugId,
            @Valid @RequestBody UpdateStatusRequest request) {
        SessionUser user = sessionService.getCurrentUser(httpRequest);
        BugResponse updated = bugService.updateStatus(user, bugId, request);
        return ResponseEntity.ok(ApiResponse.ok(updated, "Bug status updated successfully."));
    }

    // PATCH /bug_tracker/api/bugs/{bug_id}/reopen
    @PatchMapping("/{bugId}/reopen")
    public ResponseEntity<ApiResponse<BugResponse>> reopenBug(
            HttpServletRequest httpRequest, @PathVariable String bugId,
            @Valid @RequestBody ReopenBugRequest request) {
        SessionUser user = sessionService.getCurrentUser(httpRequest);
        BugResponse reopened = bugService.reopenBug(user, bugId, request);
        return ResponseEntity.ok(ApiResponse.ok(reopened, "Bug reopened successfully."));
    }

    // PATCH /bug_tracker/api/bugs/{bug_id}/reassign
    @PatchMapping("/{bugId}/reassign")
    public ResponseEntity<ApiResponse<BugResponse>> reassignBug(
            HttpServletRequest httpRequest, @PathVariable String bugId,
            @Valid @RequestBody ReassignBugRequest request) {
        SessionUser user = sessionService.getCurrentUser(httpRequest);
        BugResponse reassigned = bugService.reassignBug(user, bugId, request);
        return ResponseEntity.ok(ApiResponse.ok(reassigned, "Bug reassigned successfully."));
    }

    // POST /bug_tracker/api/bugs/{bug_id}/comments
    @PostMapping("/{bugId}/comments")
    public ResponseEntity<ApiResponse<BugCommentResponse>> addComment(
            HttpServletRequest httpRequest, @PathVariable String bugId,
            @Valid @RequestBody AddCommentRequest request) {
        SessionUser user = sessionService.getCurrentUser(httpRequest);
        BugCommentResponse comment = bugService.addCommentEndpoint(user, bugId, request);
        return ResponseEntity.ok(ApiResponse.ok(comment, "Comment added successfully."));
    }
}
