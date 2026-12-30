package com.labsure.lims.dto;

public record LaboratoryDto(
        Long id,
        String labCode,
        String name,
        String location,
        String specialty,
        boolean active
) {}
