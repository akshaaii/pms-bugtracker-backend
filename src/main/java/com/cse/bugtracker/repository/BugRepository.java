package com.cse.bugtracker.repository;

import com.cse.bugtracker.entity.Bug;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface BugRepository extends JpaRepository<Bug, String> {

    // SECURITY NOTE: Every query below uses named parameters (:param)
    // via Spring Data JPA - never raw string concatenation. This is what
    // prevents SQL injection. Spring Data turns these into prepared
    // statements automatically, so user input is always treated as data,
    // never as part of the SQL command itself.
    // Used for QA Lead role - sees all non-archived bugs, with optional filters.
    // Pageable enforces pagination so we never load 50,000 rows at once.
    @Query("SELECT b FROM Bug b WHERE b.isArchived = 0 " +
            "AND (:projectId IS NULL OR b.projectId = :projectId) " +
            "AND (:moduleId IS NULL OR b.moduleId = :moduleId) " +
            "AND (:status IS NULL OR b.status = :status) " +
            "AND (:priority IS NULL OR b.priority = :priority) " +
            "AND (:severity IS NULL OR b.severity = :severity) " +
            "AND (:assignedTo IS NULL OR b.assignedTo = :assignedTo) " +
            "AND (:search IS NULL OR UPPER(b.title) LIKE UPPER(CONCAT('%', :search, '%')) OR UPPER(b.bugId) LIKE UPPER(CONCAT('%', :search, '%')))")
    Page<Bug> findAllWithFilters(
            @Param("projectId") String projectId,
            @Param("moduleId") String moduleId,
            @Param("status") String status,
            @Param("priority") String priority,
            @Param("severity") String severity,
            @Param("assignedTo") String assignedTo,
            @Param("search") String search,
            Pageable pageable
    );

    // Used for Sr. Developer role - SAME query but assignedTo is forced
    // server-side to their own employee_id (never trust a developer-supplied
    // assignedTo filter to bypass this - the service layer always overrides it).
    @Query("SELECT b FROM Bug b WHERE b.isArchived = 0 AND b.assignedTo = :assignedTo " +
            "AND (:projectId IS NULL OR b.projectId = :projectId) " +
            "AND (:moduleId IS NULL OR b.moduleId = :moduleId) " +
            "AND (:status IS NULL OR b.status = :status) " +
            "AND (:priority IS NULL OR b.priority = :priority) " +
            "AND (:severity IS NULL OR b.severity = :severity) " +
            "AND (:search IS NULL OR UPPER(b.title) LIKE UPPER(CONCAT('%', :search, '%')) OR UPPER(b.bugId) LIKE UPPER(CONCAT('%', :search, '%')))")
    Page<Bug> findAssignedWithFilters(
            @Param("assignedTo") String assignedTo,
            @Param("projectId") String projectId,
            @Param("moduleId") String moduleId,
            @Param("status") String status,
            @Param("priority") String priority,
            @Param("severity") String severity,
            @Param("search") String search,
            Pageable pageable
    );

    // Duplicate detection - checks if a very similar bug already exists
    // in the same project+module within the last few minutes, to catch
    // accidental double-submissions (e.g. double-clicking Save).
    @Query("SELECT COUNT(b) > 0 FROM Bug b WHERE b.projectId = :projectId " +
            "AND b.moduleId = :moduleId AND UPPER(b.title) = UPPER(:title) " +
            "AND b.createdDate > :since")
    boolean existsPossibleDuplicate(
            @Param("projectId") String projectId,
            @Param("moduleId") String moduleId,
            @Param("title") String title,
            @Param("since") LocalDateTime since
    );

    Optional<Bug> findByBugIdAndIsArchived(String bugId, Integer isArchived);
}
