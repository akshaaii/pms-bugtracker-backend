package com.cse.bugtracker.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "PRJM")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class   Project {

    @Id
    @Column(name = "PRJM_SEQ_NB", length = 20)
    private String projectId;

    @Column(name = "PRJM_EDESC", length = 100, nullable = false)
    private String projectName;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;
}
