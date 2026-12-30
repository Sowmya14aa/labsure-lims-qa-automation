package com.labsure.lims.dto;

import com.labsure.lims.entity.ReportStatus;
import java.time.Instant;

public record ReportResponse(
        Long id,
        String reportReference,
        Long sampleId,
        String sampleCode,
        String sampleName,
        Long assignmentId,
        String categoryName,
        Long approvalId,
        String approvedByName,
        Long generatedById,
        String generatedByName,
        ReportStatus reportStatus,
        String summary,
        Instant generatedAt
) {}
