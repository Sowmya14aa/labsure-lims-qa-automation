package com.labsure.lims.dto;

import java.time.Instant;

public record SettingDto(
        Long id,
        String key,
        String value,
        String description,
        String updatedBy,
        Instant updatedAt
) {}
