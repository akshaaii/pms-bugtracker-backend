package com.cse.bugtracker.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "BUG_COMMENTS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BugComment {

    @Id
    @Column(name = "COMMENT_ID", length = 20)
    private String commentId;

    @Column(name = "BUG_ID", length = 20, nullable = false)
    private String bugId;

    @Column(name = "AUTHOR_ID", length = 20, nullable = false)
    private String authorId;

    @Lob
    @Column(name = "CONTENT", nullable = false)
    private String content;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;
}
