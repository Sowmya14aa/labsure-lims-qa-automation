package com.labsure.lims.dto;

import com.labsure.lims.entity.RoleName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record CreateUserRequest(
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 60, message = "Username must be between 3 and 60 characters")
        String username,
        @NotBlank(message = "Email is required")
        @Email(message = "Valid email address is required")
        String email,
        @NotBlank(message = "Full name is required")
        @Size(max = 120)
        String fullName,
        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 100, message = "Password must be at least 8 characters")
        String password,
        String department,
        @NotEmpty(message = "At least one role is required")
        Set<RoleName> roles
) {}
