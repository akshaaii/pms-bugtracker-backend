package com.cse.bugtracker.util;

import com.cse.bugtracker.repository.BugRepository;
import com.cse.bugtracker.repository.BugCommentRepository;
import com.cse.bugtracker.repository.BugScreenshotRepository;
import com.cse.bugtracker.repository.BugReopenLogRepository;
import com.cse.bugtracker.repository.BugActivityLogRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Generates unique, human-readable IDs (BUG-0001, CMT-0001, ACT-00001, etc).
 *
 * Each counter is seeded from the current max ID already in the database
 * on startup (see init() below), so restarting the app doesn't reset
 * counters back to 0 and collide with rows that already exist from a
 * previous run.
 *
 * NOTE: in a multi-server deployment this in-memory counter would need
 * to move to a DB sequence (Oracle SEQUENCE) shared across instances -
 * fine for a single-instance setup, flagged here for when you scale out.
 */
@Component
public class IdGenerator {

    @Autowired private BugRepository bugRepository;
    @Autowired private BugCommentRepository bugCommentRepository;
    @Autowired private BugScreenshotRepository bugScreenshotRepository;
    @Autowired private BugReopenLogRepository bugReopenLogRepository;
    @Autowired private BugActivityLogRepository bugActivityLogRepository;

    private final AtomicInteger bugCounter = new AtomicInteger(0);
    private final AtomicInteger commentCounter = new AtomicInteger(0);
    private final AtomicInteger activityCounter = new AtomicInteger(0);
    private final AtomicInteger screenshotCounter = new AtomicInteger(0);
    private final AtomicInteger reopenCounter = new AtomicInteger(0);

    // Runs once, right after Spring builds this bean and wires the repos in.
    @PostConstruct
    public void init() {
        bugCounter.set(maxSuffix(bugRepository.findAll().stream().map(b -> b.getBugId()), "BUG-"));
        commentCounter.set(maxSuffix(bugCommentRepository.findAll().stream().map(c -> c.getCommentId()), "CMT-"));
        screenshotCounter.set(maxSuffix(bugScreenshotRepository.findAll().stream().map(s -> s.getScreenshotId()), "SCR-"));
        reopenCounter.set(maxSuffix(bugReopenLogRepository.findAll().stream().map(r -> r.getReopenId()), "ROP-"));
        activityCounter.set(maxSuffix(bugActivityLogRepository.findAll().stream().map(a -> a.getActivityId()), "ACT-"));
    }

    private int maxSuffix(java.util.stream.Stream<String> ids, String prefix) {
        return ids
                .filter(id -> id != null && id.startsWith(prefix))
                .map(id -> id.substring(prefix.length()))
                .filter(s -> s.matches("\\d+"))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(0);
    }

    public String nextBugId() {
        return String.format("BUG-%04d", bugCounter.incrementAndGet());
    }

    public String nextCommentId() {
        return String.format("CMT-%04d", commentCounter.incrementAndGet());
    }

    public String nextActivityId() {
        return String.format("ACT-%05d", activityCounter.incrementAndGet());
    }

    public String nextScreenshotId() {
        return String.format("SCR-%04d", screenshotCounter.incrementAndGet());
    }

    public String nextReopenId() {
        return String.format("ROP-%04d", reopenCounter.incrementAndGet());
    }
}