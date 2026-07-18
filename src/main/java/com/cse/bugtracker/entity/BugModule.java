package com.cse.bugtracker.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "MODULES")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BugModule {

    @Id
    @Column(name = "MODULE_ID", length = 20)
    private String moduleId;

    @Column(name = "PROJECT_ID", length = 20, nullable = false)
    private String projectId;

    @Column(name = "MODULE_NAME", length = 100, nullable = false)
    private String moduleName;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;
}
