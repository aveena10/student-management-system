package com.aveena.student_management_system.dto;

import com.aveena.student_management_system.entity.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50, message = "Username must be 3 to 50 characters")
        String username,

        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 72, message = "Password must be 6 to 72 characters")
        String password,

        @NotNull(message = "Role is required (ADMIN, TEACHER or STUDENT)")
        Role role,

        Long studentId   // optional: only for STUDENT users
) {
}