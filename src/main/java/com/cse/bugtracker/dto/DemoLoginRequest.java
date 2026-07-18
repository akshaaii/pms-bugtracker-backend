package com.cse.bugtracker.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DemoLoginRequest {
    @NotBlank(message = "username is required")
    private String username;

    @NotBlank(message = "password is required")
    private String password;
}
