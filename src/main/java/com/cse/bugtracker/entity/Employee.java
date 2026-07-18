package com.cse.bugtracker.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "USRM")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Employee {

    @Id
    @Column(name = "USRM_USER_CD", length = 20)
    private String employeeId;

    @Column(name = "USRM_ENAME", length = 100, nullable = false)
    private String fullName;

    @Column(name = "EMAIL", length = 100, nullable = false, unique = true)
    private String email;

    // Restricted to "QA Lead" or "Sr. Developer" - validated in service layer,
    // never trust this value blindly when it arrives from a client.
    @Column(name = "ROLE", length = 50, nullable = false)
    private String role;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;
}
