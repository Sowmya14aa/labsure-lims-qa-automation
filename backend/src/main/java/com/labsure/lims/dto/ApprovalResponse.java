package com.labsure.lims.dto;

import com.labsure.lims.entity.ApprovalDecision;
import java.time.Instant;

public record ApprovalResponse(
        Long id,
        Long sampleId,
        String sampleCode,
        String sampleName,
        Long assignmentId,
        Long reviewerId,
        String reviewerName,
        ApprovalDecision decision,
        String rejectionReason,
        String comments,
        Instant decidedAt
) {}
