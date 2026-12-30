package com.labsure.lims.controller;

import com.labsure.lims.dto.PageResponse;
import com.labsure.lims.dto.SampleRequest;
import com.labsure.lims.dto.SampleResponse;
import com.labsure.lims.entity.SampleStatus;
import com.labsure.lims.service.SampleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/samples")
@Tag(name = "Samples", description = "Laboratory sample registration, search, filtering, and lifecycle management")
public class SampleController {

    private final SampleService sampleService;

    public SampleController(SampleService sampleService) {
        this.sampleService = sampleService;
    }

    @GetMapping
    @Operation(summary = "Search and filter laboratory samples with pagination")
    public ResponseEntity<PageResponse<SampleResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sampleType,
            @RequestParam(required = false) SampleStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "false") boolean includeArchived,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(sampleService.searchSamples(
                search, sampleType, status, fromDate, toDate, includeArchived, page, size));
    }

    @GetMapping("/types")
    @Operation(summary = "List distinct active sample types")
    public ResponseEntity<List<String>> types() {
        return ResponseEntity.ok(sampleService.getDistinctSampleTypes());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get sample details by ID")
    public ResponseEntity<SampleResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(sampleService.getSampleById(id));
    }

    @GetMapping("/code/{sampleCode}")
    @Operation(summary = "Get sample details by unique sample code")
    public ResponseEntity<SampleResponse> getByCode(@PathVariable String sampleCode) {
        return ResponseEntity.ok(sampleService.getSampleByCode(sampleCode));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Register a new laboratory sample (Admin only)")
    public ResponseEntity<SampleResponse> create(@Valid @RequestBody SampleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sampleService.registerSample(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update an existing laboratory sample (Admin only)")
    public ResponseEntity<SampleResponse> update(@PathVariable Long id, @Valid @RequestBody SampleRequest request) {
        return ResponseEntity.ok(sampleService.updateSample(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Archive (soft-delete) a laboratory sample (Admin only)")
    public ResponseEntity<Void> archive(@PathVariable Long id) {
        sampleService.archiveSample(id);
        return ResponseEntity.noContent().build();
    }
}
