package com.cse.bugtracker.repository;

import com.cse.bugtracker.entity.BugModule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BugModuleRepository extends JpaRepository<BugModule, String> {
    List<BugModule> findByProjectId(String projectId);
}
