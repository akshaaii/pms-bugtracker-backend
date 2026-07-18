package com.cse.bugtracker.repository;

import com.cse.bugtracker.entity.BugComment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BugCommentRepository extends JpaRepository<BugComment, String> {
    List<BugComment> findByBugIdOrderByCreatedAtAsc(String bugId);
}
