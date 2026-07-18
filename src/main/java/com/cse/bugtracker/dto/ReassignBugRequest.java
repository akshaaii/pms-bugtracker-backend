package com.cse.bugtracker.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReassignBugRequest {
    @NotBlank(message = "new_assignee_id is required")
    private String newAssigneeId;

    private String comment; // optional
}
