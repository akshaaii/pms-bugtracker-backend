package com.cse.bugtracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BugScreenshotResponse {
    private String screenshotId;
    private String fileName;
    private String fileUrl;
    private Integer fileSizeKb;
    private LocalDateTime uploadedAt;
}
