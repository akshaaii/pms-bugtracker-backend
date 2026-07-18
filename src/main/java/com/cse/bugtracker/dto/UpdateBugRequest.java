package com.cse.bugtracker.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateBugRequest {
    @NotBlank(message = "module_id is required")
    private String moduleId;

    @NotBlank(message = "title is required")
    private String title;

    @NotBlank(message = "severity is required")
    private String severity;

    @NotBlank(message = "priority is required")
    private String priority;

    @NotBlank(message = "status is required")
    private String status;

    @NotBlank(message = "environment is required")
    private String environment;

    @NotBlank(message = "description is required")
    private String description;

    private String expectedOutput;

    @NotBlank(message = "actual_result is required")
    private String actualResult;

    private String assignedToId;

    // Used for optimistic locking - the version the client last saw.
    // If it doesn't match what's in the DB right now, someone else
    // changed the bug in between and we reject the save.
    private Long versionNum;
}
