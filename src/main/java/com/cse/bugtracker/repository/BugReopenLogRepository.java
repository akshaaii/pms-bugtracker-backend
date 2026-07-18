package com.cse.bugtracker.repository;

import com.cse.bugtracker.entity.BugReopenLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BugReopenLogRepository extends JpaRepository<BugReopenLog, String> {
    List<BugReopenLog> findByBugIdOrderByReopenedAtAsc(String bugId);
}
