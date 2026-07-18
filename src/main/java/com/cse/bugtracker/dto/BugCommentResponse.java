package com.cse.bugtracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BugCommentResponse {
    private String commentId;
    private String authorId;
    private String authorName;
    private String authorRole;
    private String content;
    private LocalDateTime createdAt;
}
