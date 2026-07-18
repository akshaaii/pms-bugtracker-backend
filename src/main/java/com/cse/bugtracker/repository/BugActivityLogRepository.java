package com.cse.bugtracker.repository;

import com.cse.bugtracker.entity.BugActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BugActivityLogRepository extends JpaRepository<BugActivityLog, String> {
    List<BugActivityLog> findByBugIdOrderByCreatedAtAsc(String bugId);
}
