package com.labsure.lims.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record AssignmentRequest(
        @NotNull(message = "Sample ID is required") Long sampleId,
        @NotNull(message = "Technician ID is required") Long technicianId,
        @NotNull(message = "Test category ID is required") Long categoryId,
        LocalDate assignedDate,
        LocalDate dueDate,
        String notes
) {}
