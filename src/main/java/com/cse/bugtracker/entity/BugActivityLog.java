package com.cse.bugtracker.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "BUG_ACTIVITY_LOG")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BugActivityLog {

    @Id
    @Column(name = "ACTIVITY_ID", length = 36)
    private String activityId;

    @Column(name = "BUG_ID", length = 20, nullable = false)
    private String bugId;

    @Column(name = "ACTIVITY_TYPE", length = 30, nullable = false)
    private String activityType;

    @Column(name = "PERFORMED_BY", length = 20, nullable = false)
    private String performedBy;

    @Lob
    @Column(name = "MESSAGE", nullable = false)
    private String message;

    @Column(name = "PREVIOUS_VALUE", length = 50)
    private String previousValue;

    @Column(name = "NEW_VALUE", length = 50)
    private String newValue;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;
}
