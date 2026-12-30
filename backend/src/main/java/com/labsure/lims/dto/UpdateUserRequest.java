package com.labsure.lims.dto;

import com.labsure.lims.entity.RoleName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.Set;

public record UpdateUserRequest(
        @NotBlank(message = "Full name is required") String fullName,
        @NotBlank(message = "Email is required") @Email(message = "Valid email is required") String email,
        String department,
        boolean active,
        @NotEmpty(message = "At least one role is required") Set<RoleName> roles,
        String newPassword
) {}
