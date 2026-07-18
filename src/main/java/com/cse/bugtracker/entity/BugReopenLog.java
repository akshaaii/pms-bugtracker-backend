package com.cse.bugtracker.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "BUG_REOPEN_LOG")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BugReopenLog {

    @Id
    @Column(name = "REOPEN_ID", length = 20)
    private String reopenId;

    @Column(name = "BUG_ID", length = 20, nullable = false)
    private String bugId;

    @Column(name = "REOPEN_REASON", length = 100, nullable = false)
    private String reopenReason;

    @Lob
    @Column(name = "REOPEN_COMMENT", nullable = false)
    private String reopenComment;

    @Column(name = "SCREENSHOT_URL", length = 500)
    private String screenshotUrl;

    @Column(name = "REOPENED_BY", length = 20, nullable = false)
    private String reopenedBy;

    @Column(name = "REOPENED_AT")
    private LocalDateTime reopenedAt;
}
