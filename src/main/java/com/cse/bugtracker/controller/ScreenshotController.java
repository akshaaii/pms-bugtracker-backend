package com.cse.bugtracker.controller;

import com.cse.bugtracker.dto.ApiResponse;
import com.cse.bugtracker.dto.BugScreenshotResponse;
import com.cse.bugtracker.entity.BugScreenshot;
import com.cse.bugtracker.security.SessionService;
import com.cse.bugtracker.security.SessionUser;
import com.cse.bugtracker.service.FileStorageService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/bug_tracker/api/bugs")
public class ScreenshotController {

    @Autowired private FileStorageService fileStorageService;
    @Autowired private SessionService sessionService;

    // POST /bug_tracker/api/bugs/{bug_id}/screenshots  (multipart/form-data)
    @PostMapping("/{bugId}/screenshots")
    public ResponseEntity<ApiResponse<BugScreenshotResponse>> uploadScreenshot(
            HttpServletRequest httpRequest,
            @PathVariable String bugId,
            @RequestParam("file") MultipartFile file) {

        SessionUser user = sessionService.getCurrentUser(httpRequest);
        BugScreenshot saved = fileStorageService.uploadScreenshot(user, bugId, file);

        BugScreenshotResponse response = new BugScreenshotResponse(
                saved.getScreenshotId(), saved.getFileName(), saved.getFileUrl(),
                saved.getFileSizeKb(), saved.getUploadedAt());

        return ResponseEntity.ok(ApiResponse.ok(response, "Screenshot uploaded successfully."));
    }

    // GET /bug_tracker/api/bugs/screenshots/{screenshot_id} - streams the
    // raw image/PDF bytes back with the content-type it was uploaded as.
    // This is what the fileUrl returned above actually points to.
    @GetMapping("/screenshots/{screenshotId}")
    public ResponseEntity<byte[]> getScreenshot(@PathVariable String screenshotId) {
        BugScreenshot screenshot = fileStorageService.getScreenshotById(screenshotId);

        MediaType mediaType = screenshot.getContentType() != null
                ? MediaType.parseMediaType(screenshot.getContentType())
                : MediaType.APPLICATION_OCTET_STREAM;

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(screenshot.getFileData());
    }
}
