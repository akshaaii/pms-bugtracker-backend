package com.cse.bugtracker.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateBugRequest {
    @NotBlank(message = "project_id is required")
    private String projectId;

    @NotBlank(message = "module_id is required")
    private String moduleId;

    @NotBlank(message = "title is required")
    private String title;

    @NotBlank(message = "severity is required")
    private String severity;

    @NotBlank(message = "priority is required")
    private String priority;

    @NotBlank(message = "environment is required")
    private String environment;

    @NotBlank(message = "description is required")
    private String description;

    private String expectedOutput; // optional

    @NotBlank(message = "actual_result is required")
    private String actualResult;

    private String assignedToId; // optional at creation time
}
