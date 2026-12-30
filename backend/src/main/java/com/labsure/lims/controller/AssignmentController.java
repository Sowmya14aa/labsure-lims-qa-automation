package com.labsure.lims.controller;

import com.labsure.lims.dto.AssignmentRequest;
import com.labsure.lims.dto.AssignmentResponse;
import com.labsure.lims.entity.AssignmentStatus;
import com.labsure.lims.service.AssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assignments")
@Tag(name = "Assignments", description = "Sample assignment to laboratory technicians")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping
    @Operation(summary = "List assignments (scoped to technician's own assignments for Technician role)")
    public ResponseEntity<List<AssignmentResponse>> list(@RequestParam(required = false) Long sampleId) {
        return ResponseEntity.ok(assignmentService.listAssignments(sampleId));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Assign a sample to a technician (Admin only)")
    public ResponseEntity<AssignmentResponse> assign(@Valid @RequestBody AssignmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assignmentService.assignSample(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN')")
    @Operation(summary = "Update assignment testing progress status")
    public ResponseEntity<AssignmentResponse> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String statusStr = body.get("status");
        if (statusStr == null || statusStr.isBlank()) {
            throw new IllegalArgumentException("Status is required");
        }
        AssignmentStatus status = AssignmentStatus.valueOf(statusStr.trim().toUpperCase());
        return ResponseEntity.ok(assignmentService.updateStatus(id, status, body.get("notes")));
    }

    @PatchMapping("/{id}/start")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN')")
    @Operation(summary = "Start testing on an assigned sample")
    public ResponseEntity<AssignmentResponse> startTesting(@PathVariable Long id) {
        return ResponseEntity.ok(assignmentService.updateStatus(id, AssignmentStatus.IN_PROGRESS, "Testing started"));
    }
}
