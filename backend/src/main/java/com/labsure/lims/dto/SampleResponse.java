package com.labsure.lims.dto;

import com.labsure.lims.entity.SamplePriority;
import com.labsure.lims.entity.SampleStatus;
import java.time.Instant;
import java.time.LocalDate;

public record SampleResponse(
        Long id,
        String sampleCode,
        String sampleName,
        String sampleType,
        String clientReference,
        LocalDate receivedDate,
        String description,
        SamplePriority priority,
        SampleStatus status,
        Long laboratoryId,
        String laboratoryName,
        String laboratoryCode,
        Long registeredById,
        String registeredByName,
        boolean archived,
        Instant createdAt,
        Instant updatedAt
) {}
