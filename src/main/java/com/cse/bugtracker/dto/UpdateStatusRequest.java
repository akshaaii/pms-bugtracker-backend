package com.cse.bugtracker.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateStatusRequest {
    @NotBlank(message = "status is required")
    private String status;

    @NotBlank(message = "comment is required")
    private String comment;
}
