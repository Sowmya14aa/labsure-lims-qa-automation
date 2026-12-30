package com.labsure.lims.dto;

import java.time.Instant;

public record AuditLogResponse(
        Long id,
        Long userId,
        String username,
        String action,
        String entityName,
        String entityId,
        String previousValue,
        String updatedValue,
        String ipAddress,
        Instant createdAt
) {}
