package com.labsure.lims.dto;

import com.labsure.lims.entity.AssignmentStatus;
import java.time.Instant;
import java.time.LocalDate;

public record AssignmentResponse(
        Long id,
        Long sampleId,
        String sampleCode,
        String sampleName,
        String sampleStatus,
        Long technicianId,
        String technicianName,
        Long assignedById,
        String assignedByName,
        Long categoryId,
        String categoryCode,
        String categoryName,
        LocalDate assignedDate,
        LocalDate dueDate,
        AssignmentStatus status,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {}
