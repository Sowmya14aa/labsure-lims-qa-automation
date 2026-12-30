package com.labsure.lims.controller;

import com.labsure.lims.dto.GenerateReportRequest;
import com.labsure.lims.dto.ReportResponse;
import com.labsure.lims.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "Laboratory PDF report generation and download")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    @Operation(summary = "List laboratory reports (Viewers receive approved reports only)")
    public ResponseEntity<List<ReportResponse>> list() {
        return ResponseEntity.ok(reportService.listReports());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get laboratory report metadata by ID")
    public ResponseEntity<ReportResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(reportService.getReport(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'REVIEWER')")
    @Operation(summary = "Generate an approved PDF laboratory report (Reviewer/Admin)")
    public ResponseEntity<ReportResponse> generate(@Valid @RequestBody GenerateReportRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reportService.generateReport(request));
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "Download official PDF report document")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {
        ReportResponse meta = reportService.getReport(id);
        byte[] pdfBytes = reportService.downloadReportPdf(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + meta.reportReference() + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdfBytes.length)
                .body(pdfBytes);
    }
}
