package com.cse.bugtracker.repository;

import com.cse.bugtracker.entity.BugScreenshot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BugScreenshotRepository extends JpaRepository<BugScreenshot, String> {
    List<BugScreenshot> findByBugId(String bugId);
}
