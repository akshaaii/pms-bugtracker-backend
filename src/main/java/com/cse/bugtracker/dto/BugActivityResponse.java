package com.cse.bugtracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BugActivityResponse {
    private String activityId;
    private String activityType;
    private String performedBy;
    private String message;
    private String previousValue;
    private String newValue;
    private LocalDateTime createdAt;
}
