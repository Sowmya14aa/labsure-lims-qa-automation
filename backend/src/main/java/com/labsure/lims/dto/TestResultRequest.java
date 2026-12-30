package com.labsure.lims.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TestResultRequest(
        @NotNull(message = "Assignment ID is required") Long assignmentId,
        @NotNull(message = "Parameter ID is required") Long parameterId,
        @NotBlank(message = "Measured value is required")
        @Size(max = 255, message = "Measured value is too long")
        String measuredValue,
        @Size(max = 500, message = "Remarks must not exceed 500 characters")
        String remarks
) {}
