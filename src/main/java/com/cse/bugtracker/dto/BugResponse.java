package com.cse.bugtracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response payload for bug list/detail views.
 * Note: list view (BugSummaryResponse below) is intentionally smaller -
 * it never sends full description/comments/screenshots/timeline for every
 * row in a 20-row table, only when viewing one bug's full detail. This
 * keeps response payloads small.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BugResponse {
    private String bugId;
    private String projectId;
    private String moduleId;
    private String title;
    private String severity;
    private String priority;
    private String status;
    private String environment;
    private String description;
    private String expectedOutput;
    private String actualResult;
    private String reportedBy;
    private String assignedTo;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    private Long versionNum;
    private List<BugCommentResponse> comments;
    private List<BugActivityResponse> activityTimeline;
    private List<BugScreenshotResponse> screenshots;
}
