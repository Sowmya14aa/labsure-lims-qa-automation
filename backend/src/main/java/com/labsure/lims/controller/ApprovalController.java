package com.labsure.lims.controller;

import com.labsure.lims.dto.ApprovalDecisionRequest;
import com.labsure.lims.dto.ApprovalResponse;
import com.labsure.lims.service.ApprovalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/approvals")
@Tag(name = "Approvals", description = "Review, approval, and rejection workflow with segregation of duties")
public class ApprovalController {

    private final ApprovalService approvalService;

    public ApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'REVIEWER', 'TECHNICIAN')")
    @Operation(summary = "List approval decision history")
    public ResponseEntity<List<ApprovalResponse>> list() {
        return ResponseEntity.ok(approvalService.listApprovals());
    }

    @PostMapping("/{assignmentId}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'REVIEWER')")
    @Operation(summary = "Approve submitted test results for an assignment (Reviewer/Admin; no self-approval)")
    public ResponseEntity<ApprovalResponse> approve(
            @PathVariable Long assignmentId,
            @Valid @RequestBody(required = false) ApprovalDecisionRequest request) {
        return ResponseEntity.ok(approvalService.approve(assignmentId,
                request != null ? request : new ApprovalDecisionRequest(null, null)));
    }

    @PostMapping("/{assignmentId}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'REVIEWER')")
    @Operation(summary = "Reject submitted test results with mandatory reason (Reviewer/Admin)")
    public ResponseEntity<ApprovalResponse> reject(
            @PathVariable Long assignmentId,
            @Valid @RequestBody ApprovalDecisionRequest request) {
        return ResponseEntity.ok(approvalService.reject(assignmentId, request));
    }
}
