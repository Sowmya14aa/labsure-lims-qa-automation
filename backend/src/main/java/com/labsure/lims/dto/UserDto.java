package com.labsure.lims.dto;

import java.time.Instant;
import java.util.List;

public record UserDto(
        Long id,
        String username,
        String email,
        String fullName,
        String department,
        boolean active,
        List<String> roles,
        Instant createdAt
) {}
