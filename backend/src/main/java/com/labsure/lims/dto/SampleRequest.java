package com.labsure.lims.dto;

import com.labsure.lims.entity.SamplePriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record SampleRequest(
        @NotBlank(message = "Sample name is required")
        @Size(max = 150, message = "Sample name must not exceed 150 characters")
        String sampleName,
        @NotBlank(message = "Sample type is required")
        @Size(max = 60, message = "Sample type must not exceed 60 characters")
        String sampleType,
        @NotBlank(message = "Client or reference name is required")
        @Size(max = 120, message = "Client reference must not exceed 120 characters")
        String clientReference,
        @NotNull(message = "Received date is required")
        @PastOrPresent(message = "Received date cannot be in the future")
        LocalDate receivedDate,
        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,
        @NotNull(message = "Priority is required")
        SamplePriority priority,
        @NotNull(message = "Laboratory selection is required")
        Long laboratoryId
) {}
