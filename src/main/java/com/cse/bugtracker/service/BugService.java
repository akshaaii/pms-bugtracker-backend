package com.cse.bugtracker.service;

import com.cse.bugtracker.dto.*;
import com.cse.bugtracker.entity.*;
import com.cse.bugtracker.exception.ForbiddenException;
import com.cse.bugtracker.exception.InvalidStatusTransitionException;
import com.cse.bugtracker.exception.ResourceNotFoundException;
import com.cse.bugtracker.exception.ValidationException;
import com.cse.bugtracker.repository.*;
import com.cse.bugtracker.security.SessionUser;
import com.cse.bugtracker.util.IdGenerator;
import com.cse.bugtracker.util.InputSanitizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class BugService {

    private static final Set<String> VALID_SEVERITIES = Set.of("CRITICAL", "MAJOR", "MINOR", "TRIVIAL");
    private static final Set<String> VALID_PRIORITIES = Set.of("HIGH", "MEDIUM", "LOW");
    private static final Set<String> VALID_ENVIRONMENTS = Set.of("Development", "SIT", "UAT", "Production");

    private static final int TITLE_MAX_LEN = 255;
    private static final int DESC_MAX_LEN = 4000;
    private static final int COMMENT_MAX_LEN = 2000;

    @Autowired private BugRepository bugRepository;
    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private ProjectRepository projectRepository;
    @Autowired private BugModuleRepository moduleRepository;
    @Autowired private BugCommentRepository commentRepository;
    @Autowired private BugActivityLogRepository activityLogRepository;
    @Autowired private BugScreenshotRepository screenshotRepository;
    @Autowired private BugReopenLogRepository reopenLogRepository;
    @Autowired private IdGenerator idGenerator;

    // GET ALL BUGS  ->  GET /bug_tracker/api/bugs
    // Role-based visibility: QA Lead sees everything, Sr. Developer sees
    // ONLY their own assigned bugs - enforced here server-side, the
    // assignedTo filter is never taken from the request for developers.
    // Always paginated (default page size 20) to avoid loading the whole table.
    public Page<BugSummaryResponse> getAllBugs(SessionUser user, String projectId, String moduleId,
                                                String status, String priority, String severity,
                                                String assignedTo, String search, int page, int size) {

        // Cap page size to prevent someone requesting size=999999 and pulling everything anyway
        int safeSize = Math.min(size, 100);
        Pageable pageable = PageRequest.of(page, safeSize);

        Page<Bug> bugs;
        if ("Sr. Developer".equals(user.getRole())) {

            // Force-override: a developer can NEVER see another developer's bugs,
            // even if they pass a different assignedTo in the query string.
            bugs = bugRepository.findAssignedWithFilters(
                    user.getEmployeeId(), projectId, moduleId, status, priority, severity, search, pageable);
        } else {
            bugs = bugRepository.findAllWithFilters(
                    projectId, moduleId, status, priority, severity, assignedTo, search, pageable);
        }

        return bugs.map(this::toSummary);
    }

    // GET BUG BY ID  ->  GET /bug_tracker/api/bugs/{bug_id}
    // A developer trying to view a bug not assigned to them is blocked here.
    public BugResponse getBugById(SessionUser user, String bugId) {
        Bug bug = findBugOrThrow(bugId);

        if ("Sr. Developer".equals(user.getRole()) && !user.getEmployeeId().equals(bug.getAssignedTo())) {
            throw new ForbiddenException("FORBIDDEN", "You can only view bugs assigned to you");
        }

        return toFullResponse(bug);
    }

    // CREATE BUG  ->  POST /bug_tracker/api/bugs
    // Only QA Lead can create. All fields validated and sanitized against XSS.
    // Duplicate-submission guard included.
    @Transactional
    public BugResponse createBug(SessionUser user, CreateBugRequest req) {
        if (!"QA Lead".equals(user.getRole())) {
            throw new ForbiddenException("FORBIDDEN", "Only testers (QA Lead) can create bugs");
        }

        // --- Validate referenced IDs actually exist ---
        Project project = projectRepository.findById(req.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("PROJECT_NOT_FOUND", "No project found with the given project_id"));
        BugModule module = moduleRepository.findById(req.getModuleId())
                .orElseThrow(() -> new ResourceNotFoundException("MODULE_NOT_FOUND", "No module found with the given module_id"));
        if (!module.getProjectId().equals(project.getProjectId())) {
            throw new ValidationException("VALIDATION_ERROR", "module_id does not belong to the given project_id");
        }

        // --- Validate enum-like fields against the fixed allowed set ---
        String severity = req.getSeverity() == null ? null : req.getSeverity().toUpperCase();
        String priority = req.getPriority() == null ? null : req.getPriority().toUpperCase();
        if (!VALID_SEVERITIES.contains(severity)) {
            throw new ValidationException("VALIDATION_ERROR", "severity must be one of " + VALID_SEVERITIES);
        }
        if (!VALID_PRIORITIES.contains(priority)) {
            throw new ValidationException("VALIDATION_ERROR", "priority must be one of " + VALID_PRIORITIES);
        }
        if (!VALID_ENVIRONMENTS.contains(req.getEnvironment())) {
            throw new ValidationException("VALIDATION_ERROR", "environment must be one of " + VALID_ENVIRONMENTS);
        }

        // --- Sanitize all free text fields (XSS protection) + enforce max length ---
        String title = InputSanitizer.validateAndSanitize(req.getTitle(), "title", TITLE_MAX_LEN, true);
        String description = InputSanitizer.validateAndSanitize(req.getDescription(), "description", DESC_MAX_LEN, true);
        String expectedOutput = InputSanitizer.validateAndSanitize(req.getExpectedOutput(), "expected_output", DESC_MAX_LEN, false);
        String actualResult = InputSanitizer.validateAndSanitize(req.getActualResult(), "actual_result", DESC_MAX_LEN, true);

        // --- Validate optional assignee is actually a developer ---
        if (req.getAssignedToId() != null && !req.getAssignedToId().isBlank()) {
            Employee assignee = employeeRepository.findById(req.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("EMPLOYEE_NOT_FOUND", "Assignee not found"));
            if (!"Sr. Developer".equals(assignee.getRole())) {
                throw new ValidationException("INVALID_ASSIGNEE", "assigned_to must be a Sr. Developer");
            }
        }

        // --- Duplicate-submission guard: same title+project+module in the last 60 seconds ---
        LocalDateTime since = LocalDateTime.now().minusSeconds(60);
        if (bugRepository.existsPossibleDuplicate(req.getProjectId(), req.getModuleId(), title, since)) {
            throw new ValidationException("DUPLICATE_SUBMISSION",
                    "An identical bug was just submitted. Please check the bug list before submitting again.");
        }

        Bug bug = new Bug();
        bug.setBugId(idGenerator.nextBugId());
        bug.setProjectId(req.getProjectId());
        bug.setModuleId(req.getModuleId());
        bug.setTitle(title);
        bug.setSeverity(severity);
        bug.setPriority(priority);
        bug.setStatus(BugStatus.OPEN);
        bug.setEnvironment(req.getEnvironment());
        bug.setDescription(description);
        bug.setExpectedOutput(expectedOutput);
        bug.setActualResult(actualResult);
        bug.setReportedBy(user.getEmployeeId());
        bug.setAssignedTo(req.getAssignedToId());
        bug.setIsArchived(0);
        bug.setCreatedDate(LocalDateTime.now());
        bug.setUpdatedDate(LocalDateTime.now());

        bug = bugRepository.save(bug);

        logActivity(bug.getBugId(), "report", user.getEmployeeId(),
                "Bug created by " + user.getFullName(), null, BugStatus.OPEN);

        return toFullResponse(bug);
    }

    // UPDATE BUG  ->  PUT /bug_tracker/api/bugs/{bug_id}
    // Only the original reporter (QA Lead) may edit. Optimistic locking via
    // versionNum prevents silently overwriting a concurrent edit.
    @Transactional
    public BugResponse updateBug(SessionUser user, String bugId, UpdateBugRequest req) {
        Bug bug = findBugOrThrow(bugId);

        if (!"QA Lead".equals(user.getRole()) || !user.getEmployeeId().equals(bug.getReportedBy())) {
            throw new ForbiddenException("FORBIDDEN", "Only the original reporter can edit this bug");
        }

        // Optimistic lock check - if the client's version doesn't match the
        // current DB version, someone else changed it first.
        if (req.getVersionNum() != null && !req.getVersionNum().equals(bug.getVersionNum())) {
            throw new OptimisticLockingFailureException("Bug was modified by someone else");
        }

        if (!"QA Lead".equals(user.getRole()) || !BugStatus.isAllowedForRole(req.getStatus(), "QA Lead")) {

            // status here is being set directly via edit - only allow tester-permitted values
            if (!BugStatus.isValidStatus(req.getStatus())) {
                throw new ValidationException("VALIDATION_ERROR", "Invalid status value");
            }
        }

        String oldTitle = bug.getTitle();
        String oldSeverity = bug.getSeverity();
        String oldPriority = bug.getPriority();
        String oldStatus = bug.getStatus();
        String oldAssignedTo = bug.getAssignedTo();

        String severity = req.getSeverity().toUpperCase();
        String priority = req.getPriority().toUpperCase();
        if (!VALID_SEVERITIES.contains(severity)) {
            throw new ValidationException("VALIDATION_ERROR", "severity must be one of " + VALID_SEVERITIES);
        }
        if (!VALID_PRIORITIES.contains(priority)) {
            throw new ValidationException("VALIDATION_ERROR", "priority must be one of " + VALID_PRIORITIES);
        }
        if (!VALID_ENVIRONMENTS.contains(req.getEnvironment())) {
            throw new ValidationException("VALIDATION_ERROR", "environment must be one of " + VALID_ENVIRONMENTS);
        }

        String title = InputSanitizer.validateAndSanitize(req.getTitle(), "title", TITLE_MAX_LEN, true);
        String description = InputSanitizer.validateAndSanitize(req.getDescription(), "description", DESC_MAX_LEN, true);
        String expectedOutput = InputSanitizer.validateAndSanitize(req.getExpectedOutput(), "expected_output", DESC_MAX_LEN, false);
        String actualResult = InputSanitizer.validateAndSanitize(req.getActualResult(), "actual_result", DESC_MAX_LEN, true);

        if (req.getAssignedToId() != null && !req.getAssignedToId().equals(bug.getAssignedTo())) {
            Employee assignee = employeeRepository.findById(req.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("EMPLOYEE_NOT_FOUND", "Assignee not found"));
            if (!"Sr. Developer".equals(assignee.getRole())) {
                throw new ValidationException("INVALID_ASSIGNEE", "assigned_to must be a Sr. Developer");
            }
        }

        bug.setModuleId(req.getModuleId());
        bug.setTitle(title);
        bug.setSeverity(severity);
        bug.setPriority(priority);
        bug.setStatus(req.getStatus());
        bug.setEnvironment(req.getEnvironment());
        bug.setDescription(description);
        bug.setExpectedOutput(expectedOutput);
        bug.setActualResult(actualResult);
        bug.setAssignedTo(req.getAssignedToId());
        bug.setUpdatedDate(LocalDateTime.now());

        bug = bugRepository.save(bug); // throws OptimisticLockingFailureException automatically if version mismatch happens at flush time too

        if (!oldTitle.equals(title)) logActivity(bugId, "edit", user.getEmployeeId(), "Title updated", oldTitle, title);
        if (!oldSeverity.equals(severity)) logActivity(bugId, "edit", user.getEmployeeId(), "Severity changed", oldSeverity, severity);
        if (!oldPriority.equals(priority)) logActivity(bugId, "edit", user.getEmployeeId(), "Priority changed", oldPriority, priority);
        if (!oldStatus.equals(req.getStatus())) logActivity(bugId, "status_change", user.getEmployeeId(), "Status changed", oldStatus, req.getStatus());
        if (oldAssignedTo == null ? req.getAssignedToId() != null : !oldAssignedTo.equals(req.getAssignedToId())) {
            logActivity(bugId, "reassign", user.getEmployeeId(), "Bug reassigned", oldAssignedTo, req.getAssignedToId());
        }

        return toFullResponse(bug);
    }

    // UPDATE STATUS  ->  PATCH /bug_tracker/api/bugs/{bug_id}/status
    // Validates: role is allowed to set this status, AND the transition
    // from current status to new status is a legal workflow step (no
    // skipping straight from OPEN to CLOSED).
    @Transactional
    public BugResponse updateStatus(SessionUser user, String bugId, UpdateStatusRequest req) {
        Bug bug = findBugOrThrow(bugId);

        if ("Sr. Developer".equals(user.getRole()) && !user.getEmployeeId().equals(bug.getAssignedTo())) {
            throw new ForbiddenException("FORBIDDEN", "You can only update bugs assigned to you");
        }

        String newStatus = req.getStatus();
        if (!BugStatus.isValidStatus(newStatus)) {
            throw new ValidationException("VALIDATION_ERROR", "Invalid status value");
        }
        if (!BugStatus.isAllowedForRole(newStatus, user.getRole())) {
            throw new ForbiddenException("FORBIDDEN", "Your role is not permitted to set status to " + newStatus);
        }
        if (!BugStatus.isValidTransition(bug.getStatus(), newStatus)) {
            throw new InvalidStatusTransitionException(
                    "Cannot move from " + bug.getStatus() + " directly to " + newStatus);
        }

        String comment = InputSanitizer.validateAndSanitize(req.getComment(), "comment", COMMENT_MAX_LEN, true);

        String oldStatus = bug.getStatus();
        bug.setStatus(newStatus);
        bug.setUpdatedDate(LocalDateTime.now());
        bug = bugRepository.save(bug);

        addComment(bug.getBugId(), user, comment);
        logActivity(bugId, "status_change", user.getEmployeeId(),
                "Status changed from " + oldStatus + " to " + newStatus, oldStatus, newStatus);

        return toFullResponse(bug);
    }

    // REOPEN BUG  ->  PATCH /bug_tracker/api/bugs/{bug_id}/reopen
    // Only QA Lead, only when current status is RESOLVED.
    @Transactional
    public BugResponse reopenBug(SessionUser user, String bugId, ReopenBugRequest req) {
        Bug bug = findBugOrThrow(bugId);

        if (!"QA Lead".equals(user.getRole())) {
            throw new ForbiddenException("FORBIDDEN", "Only testers (QA Lead) can reopen bugs");
        }
        if (!BugStatus.RESOLVED.equals(bug.getStatus())) {
            throw new InvalidStatusTransitionException(
                    "Bug is not in RESOLVED status and cannot be reopened (current status: " + bug.getStatus() + ")");
        }

        String reason = InputSanitizer.validateAndSanitize(req.getReopenReason(), "reopen_reason", 100, true);
        String comment = InputSanitizer.validateAndSanitize(req.getComment(), "comment", COMMENT_MAX_LEN, true);

        BugReopenLog log = new BugReopenLog();
        log.setReopenId(idGenerator.nextReopenId());
        log.setBugId(bugId);
        log.setReopenReason(reason);
        log.setReopenComment(comment);
        log.setScreenshotUrl(req.getScreenshotUrl());
        log.setReopenedBy(user.getEmployeeId());
        log.setReopenedAt(LocalDateTime.now());
        reopenLogRepository.save(log);

        String oldStatus = bug.getStatus();
        bug.setStatus(BugStatus.REOPENED);
        bug.setUpdatedDate(LocalDateTime.now());
        bug = bugRepository.save(bug);

        logActivity(bugId, "reopen", user.getEmployeeId(),
                "Bug reopened: " + reason, oldStatus, BugStatus.REOPENED);

        return toFullResponse(bug);
    }

    // REASSIGN BUG  ->  PATCH /bug_tracker/api/bugs/{bug_id}/reassign
    // Only Sr. Developer, only to another Sr. Developer (never to self).
    @Transactional
    public BugResponse reassignBug(SessionUser user, String bugId, ReassignBugRequest req) {
        Bug bug = findBugOrThrow(bugId);

        if (!"Sr. Developer".equals(user.getRole()) || !user.getEmployeeId().equals(bug.getAssignedTo())) {
            throw new ForbiddenException("FORBIDDEN", "Only the currently assigned developer can reassign this bug");
        }

        if (req.getNewAssigneeId().equals(user.getEmployeeId())) {
            throw new ValidationException("INVALID_ASSIGNEE", "Cannot reassign a bug to yourself");
        }

        Employee newAssignee = employeeRepository.findById(req.getNewAssigneeId())
                .orElseThrow(() -> new ResourceNotFoundException("EMPLOYEE_NOT_FOUND", "New assignee not found"));
        if (!"Sr. Developer".equals(newAssignee.getRole())) {
            throw new ValidationException("INVALID_ASSIGNEE", "New assignee is not a developer");
        }

        String comment = req.getComment() == null || req.getComment().isBlank()
                ? null
                : InputSanitizer.validateAndSanitize(req.getComment(), "comment", COMMENT_MAX_LEN, false);

        String oldAssignee = bug.getAssignedTo();
        bug.setAssignedTo(newAssignee.getEmployeeId());
        bug.setUpdatedDate(LocalDateTime.now());
        bug = bugRepository.save(bug);

        if (comment != null) addComment(bug.getBugId(), user, comment);
        logActivity(bugId, "reassign", user.getEmployeeId(),
                "Bug reassigned from " + oldAssignee + " to " + newAssignee.getEmployeeId(),
                oldAssignee, newAssignee.getEmployeeId());

        return toFullResponse(bug);
    }

    // ADD COMMENT  ->  POST /bug_tracker/api/bugs/{bug_id}/comments
    @Transactional
    public BugCommentResponse addCommentEndpoint(SessionUser user, String bugId, AddCommentRequest req) {
        Bug bug = findBugOrThrow(bugId);

        if ("Sr. Developer".equals(user.getRole()) && !user.getEmployeeId().equals(bug.getAssignedTo())) {
            throw new ForbiddenException("FORBIDDEN", "You can only comment on bugs assigned to you");
        }

        String content = InputSanitizer.validateAndSanitize(req.getContent(), "content", COMMENT_MAX_LEN, true);
        BugComment comment = addComment(bugId, user, content);

        Employee author = employeeRepository.findById(user.getEmployeeId()).orElse(null);
        return new BugCommentResponse(comment.getCommentId(), comment.getAuthorId(),
                user.getFullName(), user.getRole(), comment.getContent(), comment.getCreatedAt());
    }

    // ------------------------------------------------------------------------
    // Internal helpers
    // ------------------------------------------------------------------------

    private BugComment addComment(String bugId, SessionUser user, String content) {
        BugComment comment = new BugComment();
        comment.setCommentId(idGenerator.nextCommentId());
        comment.setBugId(bugId);
        comment.setAuthorId(user.getEmployeeId());
        comment.setContent(content);
        comment.setCreatedAt(LocalDateTime.now());
        return commentRepository.save(comment);
    }

    private void logActivity(String bugId, String type, String performedBy, String message,
                              String previousValue, String newValue) {
        BugActivityLog log = new BugActivityLog();
        log.setActivityId(idGenerator.nextActivityId());
        log.setBugId(bugId);
        log.setActivityType(type);
        log.setPerformedBy(performedBy);
        log.setMessage(message);
        log.setPreviousValue(previousValue);
        log.setNewValue(newValue);
        log.setCreatedAt(LocalDateTime.now());
        activityLogRepository.save(log);
    }

    private Bug findBugOrThrow(String bugId) {
        return bugRepository.findByBugIdAndIsArchived(bugId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("BUG_NOT_FOUND", "No bug found with the given bug_id"));
    }

    private BugSummaryResponse toSummary(Bug b) {
        return new BugSummaryResponse(b.getBugId(), b.getProjectId(), b.getModuleId(), b.getTitle(),
                b.getSeverity(), b.getPriority(), b.getStatus(), b.getReportedBy(), b.getAssignedTo(),
                b.getCreatedDate(), b.getUpdatedDate());
    }

    private BugResponse toFullResponse(Bug b) {
        List<BugCommentResponse> comments = commentRepository.findByBugIdOrderByCreatedAtAsc(b.getBugId())
                .stream()
                .map(c -> {
                    Employee author = employeeRepository.findById(c.getAuthorId()).orElse(null);
                    return new BugCommentResponse(c.getCommentId(), c.getAuthorId(),
                            author != null ? author.getFullName() : c.getAuthorId(),
                            author != null ? author.getRole() : "",
                            c.getContent(), c.getCreatedAt());
                })
                .collect(Collectors.toList());

        List<BugActivityResponse> activity = activityLogRepository.findByBugIdOrderByCreatedAtAsc(b.getBugId())
                .stream()
                .map(a -> new BugActivityResponse(a.getActivityId(), a.getActivityType(), a.getPerformedBy(),
                        a.getMessage(), a.getPreviousValue(), a.getNewValue(), a.getCreatedAt()))
                .collect(Collectors.toList());

        List<BugScreenshotResponse> screenshots = screenshotRepository.findByBugId(b.getBugId())
                .stream()
                .map(s -> new BugScreenshotResponse(s.getScreenshotId(), s.getFileName(), s.getFileUrl(),
                        s.getFileSizeKb(), s.getUploadedAt()))
                .collect(Collectors.toList());

        return new BugResponse(b.getBugId(), b.getProjectId(), b.getModuleId(), b.getTitle(), b.getSeverity(),
                b.getPriority(), b.getStatus(), b.getEnvironment(), b.getDescription(), b.getExpectedOutput(),
                b.getActualResult(), b.getReportedBy(), b.getAssignedTo(), b.getCreatedDate(), b.getUpdatedDate(),
                b.getVersionNum(), comments, activity, screenshots);
    }
}
