package com.labsure.lims.dto;

import jakarta.validation.constraints.Size;

public record ApprovalDecisionRequest(
        @Size(max = 1000, message = "Rejection reason must not exceed 1000 characters")
        String rejectionReason,
        @Size(max = 1000, message = "Comments must not exceed 1000 characters")
        String comments
) {}
