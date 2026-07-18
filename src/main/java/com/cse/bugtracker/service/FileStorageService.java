package com.cse.bugtracker.service;

import com.cse.bugtracker.entity.BugScreenshot;
import com.cse.bugtracker.exception.ResourceNotFoundException;
import com.cse.bugtracker.exception.ValidationException;
import com.cse.bugtracker.repository.BugRepository;
import com.cse.bugtracker.repository.BugScreenshotRepository;
import com.cse.bugtracker.security.SessionUser;
import com.cse.bugtracker.util.IdGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Handles screenshot uploads and retrieval. Screenshots are stored directly
 * in Oracle (BUG_SCREENSHOTS.FILE_DATA, a BLOB) rather than on local disk -
 * this keeps the app's file storage inside the same database backup/restore
 * story as everything else, and avoids depending on a writable folder
 * existing on whatever machine the app is deployed to.
 *
 * Validation covers:
 *  - INVALID_FILE_TYPE: only JPG/PNG/PDF accepted, checked by both
 *    extension AND actual content-type (never trust just the filename).
 *  - FILE_TOO_LARGE: enforced here AND in application.properties
 *    (defense in depth - if one config is ever wrong, the other still catches it).
 */
@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "pdf");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/png", "application/pdf");
    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024; // 5MB

    @Autowired private BugScreenshotRepository screenshotRepository;
    @Autowired private BugRepository bugRepository;
    @Autowired private IdGenerator idGenerator;

    @Transactional
    public BugScreenshot uploadScreenshot(SessionUser user, String bugId, MultipartFile file) {
        if (!bugRepository.existsById(bugId)) {
            throw new ResourceNotFoundException("BUG_NOT_FOUND", "No bug found with the given bug_id");
        }

        if (file == null || file.isEmpty()) {
            throw new ValidationException("VALIDATION_ERROR", "No file was provided");
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new ValidationException("FILE_TOO_LARGE", "File size exceeds the 5MB limit");
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isBlank()) {
            throw new ValidationException("VALIDATION_ERROR", "File name is missing");
        }

        String extension = getExtension(originalName).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new ValidationException("INVALID_FILE_TYPE", "File type not supported. Only JPG, PNG, PDF allowed");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new ValidationException("INVALID_FILE_TYPE", "File content does not match an allowed image/PDF type");
        }

        try {
            // Store just the original filename's base name (sanitized) for
            // display purposes - the raw name is never trusted on its own,
            // but since nothing writes to disk with it anymore, path
            // traversal isn't a risk here, only display safety.
            String safeDisplayName = sanitizeFileNameForDisplay(originalName);

            BugScreenshot screenshot = new BugScreenshot();
            screenshot.setScreenshotId(idGenerator.nextScreenshotId());
            screenshot.setBugId(bugId);
            screenshot.setFileName(safeDisplayName);
            screenshot.setFileData(file.getBytes());
            screenshot.setContentType(contentType);
            screenshot.setFileSizeKb((int) (file.getSize() / 1024));
            screenshot.setUploadedBy(user.getEmployeeId());
            screenshot.setUploadedAt(LocalDateTime.now());
            // Real, servable route - ScreenshotController's GET endpoint
            // streams FILE_DATA back for this screenshot ID.
            screenshot.setFileUrl("/bug_tracker/api/bugs/screenshots/" + screenshot.getScreenshotId());

            return screenshotRepository.save(screenshot);

        } catch (IOException e) {
            throw new RuntimeException("Failed to read uploaded file", e);
        }
    }

    public List<BugScreenshot> getScreenshotsForBug(String bugId) {
        return screenshotRepository.findByBugId(bugId);
    }

    public BugScreenshot getScreenshotById(String screenshotId) {
        return screenshotRepository.findById(screenshotId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "SCREENSHOT_NOT_FOUND", "No screenshot found with the given screenshot_id"));
    }

    private String getExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot == -1 ? "" : filename.substring(dot + 1);
    }

    /** Strips any path separators / parent-directory references before using the name for display. */
    private String sanitizeFileNameForDisplay(String name) {
        String base = Paths.get(name).getFileName().toString();
        return base.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
