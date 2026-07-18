package com.cse.bugtracker.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReopenBugRequest {
    @NotBlank(message = "reopen_reason is required")
    private String reopenReason;

    @NotBlank(message = "comment is required")
    private String comment;

    private String screenshotUrl; // optional
}
