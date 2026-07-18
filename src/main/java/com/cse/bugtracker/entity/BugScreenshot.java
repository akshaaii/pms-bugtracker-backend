package com.cse.bugtracker.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "BUG_SCREENSHOTS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BugScreenshot {

    @Id
    @Column(name = "SCREENSHOT_ID", length = 20)
    private String screenshotId;

    @Column(name = "BUG_ID", length = 20, nullable = false)
    private String bugId;

    @Column(name = "FILE_NAME", length = 255, nullable = false)
    private String fileName;

    @Column(name = "FILE_URL", length = 500, nullable = false)
    private String fileUrl;

    @Column(name = "FILE_SIZE_KB")
    private Integer fileSizeKb;

    // Actual image/PDF bytes, stored directly in Oracle rather than on
    // local disk - this is what ScreenshotController streams back on GET.
    @Lob
    @Column(name = "FILE_DATA")
    private byte[] fileData;

    @Column(name = "CONTENT_TYPE", length = 100)
    private String contentType;

    @Column(name = "UPLOADED_BY", length = 20, nullable = false)
    private String uploadedBy;

    @Column(name = "UPLOADED_AT")
    private LocalDateTime uploadedAt;
}
