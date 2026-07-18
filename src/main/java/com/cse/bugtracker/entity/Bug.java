package com.cse.bugtracker.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "BUGS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bug {

    @Id
    @Column(name = "BUG_ID", length = 20)
    private String bugId;

    @Column(name = "PROJECT_ID", length = 20, nullable = false)
    private String projectId;

    @Column(name = "MODULE_ID", length = 20, nullable = false)
    private String moduleId;

    @Column(name = "TITLE", length = 255, nullable = false)
    private String title;

    @Column(name = "SEVERITY", length = 20, nullable = false)
    private String severity;

    @Column(name = "PRIORITY", length = 10, nullable = false)
    private String priority;

    @Column(name = "STATUS", length = 30, nullable = false)
    private String status;

    @Column(name = "ENVIRONMENT", length = 20, nullable = false)
    private String environment;

    @Lob
    @Column(name = "DESCRIPTION", nullable = false)
    private String description;

    @Lob
    @Column(name = "EXPECTED_OUTPUT")
    private String expectedOutput;

    @Lob
    @Column(name = "ACTUAL_RESULT", nullable = false)
    private String actualResult;

    @Column(name = "REPORTED_BY", length = 20, nullable = false)
    private String reportedBy;

    @Column(name = "ASSIGNED_TO", length = 20)
    private String assignedTo;

    @Column(name = "IS_ARCHIVED")
    private Integer isArchived = 0;

    @Column(name = "CREATED_DATE")
    private LocalDateTime createdDate;

    @Column(name = "UPDATED_DATE")
    private LocalDateTime updatedDate;

    // Optimistic locking - prevents two users editing the same bug from
    // silently overwriting each other. Hibernate auto-increments this
    // on every update. If two people load the same bug and both try to
    // save, the second save fails with OptimisticLockException because
    // the version number they have is stale. That's caught in the
    // service layer and returned as a clear 409 CONFLICT to the client
    // instead of silently overwriting data.
    //
    // Requires a VERSION_NUM column on the BUGS table:
    //   ALTER TABLE bugs ADD version_num NUMBER DEFAULT 0;
    @Version
    @Column(name = "VERSION_NUM")
    private Long versionNum;
}
