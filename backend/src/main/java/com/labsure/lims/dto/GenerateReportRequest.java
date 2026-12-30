package com.labsure.lims.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GenerateReportRequest(
        @NotNull(message = "Assignment ID is required") Long assignmentId,
        @Size(max = 1000, message = "Summary must not exceed 1000 characters") String summary
) {}
