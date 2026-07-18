package com.cse.bugtracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/** Lightweight version used in list/table views - no description, comments, etc. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BugSummaryResponse {
    private String bugId;
    private String projectId;
    private String moduleId;
    private String title;
    private String severity;
    private String priority;
    private String status;
    private String reportedBy;
    private String assignedTo;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
}
