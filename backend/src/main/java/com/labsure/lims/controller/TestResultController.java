package com.labsure.lims.controller;

import com.labsure.lims.dto.TestResultRequest;
import com.labsure.lims.dto.TestResultResponse;
import com.labsure.lims.entity.ResultStatus;
import com.labsure.lims.service.TestResultService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/results")
@Tag(name = "Test Results", description = "Analytical parameter recording and submission for review")
public class TestResultController {

    private final TestResultService resultService;

    public TestResultController(TestResultService resultService) {
        this.resultService = resultService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN', 'REVIEWER', 'VIEWER')")
    @Operation(summary = "List test results filtered by assignment, sample, or status")
    public ResponseEntity<List<TestResultResponse>> list(
            @RequestParam(required = false) Long assignmentId,
            @RequestParam(required = false) Long sampleId,
            @RequestParam(required = false) ResultStatus status) {
        return ResponseEntity.ok(resultService.listResults(assignmentId, sampleId, status));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN')")
    @Operation(summary = "Save or update a test parameter result")
    public ResponseEntity<TestResultResponse> save(@Valid @RequestBody TestResultRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(resultService.saveResult(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN')")
    @Operation(summary = "Update an existing non-approved test result")
    public ResponseEntity<TestResultResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody TestResultRequest request) {
        return ResponseEntity.ok(resultService.updateResult(id, request));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN')")
    @Operation(summary = "Submit test results for review by result ID")
    public ResponseEntity<TestResultResponse> submitSingle(@PathVariable Long id) {
        return ResponseEntity.ok(resultService.submitSingleResult(id));
    }

    @PostMapping("/assignment/{assignmentId}/submit")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECHNICIAN')")
    @Operation(summary = "Submit all recorded results for an assignment for review")
    public ResponseEntity<List<TestResultResponse>> submitAssignment(@PathVariable Long assignmentId) {
        return ResponseEntity.ok(resultService.submitAssignmentResults(assignmentId));
    }
}
