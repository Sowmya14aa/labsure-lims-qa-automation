package com.labsure.lims.service;

import com.labsure.lims.dto.GenerateReportRequest;
import com.labsure.lims.dto.ReportResponse;
import com.labsure.lims.entity.*;
import com.labsure.lims.exception.BusinessRuleException;
import com.labsure.lims.exception.ResourceNotFoundException;
import com.labsure.lims.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final GeneratedReportRepository reportRepository;
    private final AssignmentService assignmentService;
    private final ResultApprovalRepository approvalRepository;
    private final TestResultRepository resultRepository;
    private final AppSettingRepository settingRepository;
    private final PdfReportService pdfReportService;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;

    public ReportService(GeneratedReportRepository reportRepository,
                         AssignmentService assignmentService,
                         ResultApprovalRepository approvalRepository,
                         TestResultRepository resultRepository,
                         AppSettingRepository settingRepository,
                         PdfReportService pdfReportService,
                         CurrentUserService currentUserService,
                         AuditService auditService) {
        this.reportRepository = reportRepository;
        this.assignmentService = assignmentService;
        this.approvalRepository = approvalRepository;
        this.resultRepository = resultRepository;
        this.settingRepository = settingRepository;
        this.pdfReportService = pdfReportService;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> listReports() {
        User current = currentUserService.getCurrentUser();
        boolean viewerOnly = currentUserService.hasRole(current, RoleName.VIEWER)
                && !currentUserService.hasRole(current, RoleName.ADMIN)
                && !currentUserService.hasRole(current, RoleName.REVIEWER)
                && !currentUserService.hasRole(current, RoleName.TECHNICIAN);

        List<GeneratedReport> reports = viewerOnly
                ? reportRepository.findByReportStatusOrderByGeneratedAtDesc(ReportStatus.APPROVED)
                : reportRepository.findAllByOrderByGeneratedAtDesc();
        return reports.stream().map(DtoMapper::toReportResponse).toList();
    }

    @Transactional(readOnly = true)
    public ReportResponse getReport(Long id) {
        GeneratedReport report = findByIdOrThrow(id);
        enforceViewerAccess(report);
        return DtoMapper.toReportResponse(report);
    }

    @Transactional
    public ReportResponse generateReport(GenerateReportRequest req) {
        SampleAssignment assignment = assignmentService.findByIdOrThrow(req.assignmentId());
        Sample sample = assignment.getSample();
        if (sample.getStatus() != SampleStatus.APPROVED && sample.getStatus() != SampleStatus.COMPLETED) {
            throw new BusinessRuleException("Laboratory reports can only be generated after results are APPROVED");
        }

        ResultApproval approval = approvalRepository.findFirstByAssignmentIdOrderByDecidedAtDesc(assignment.getId())
                .filter(a -> a.getDecision() == ApprovalDecision.APPROVED)
                .orElseThrow(() -> new BusinessRuleException("No APPROVED review record found for this assignment"));

        User actor = currentUserService.getCurrentUser();
        GeneratedReport report = new GeneratedReport();
        report.setReportReference(generateUniqueReference());
        report.setSample(sample);
        report.setAssignment(assignment);
        report.setApproval(approval);
        report.setGeneratedBy(actor);
        report.setReportStatus(ReportStatus.APPROVED);
        report.setSummary(req.summary() != null && !req.summary().isBlank()
                ? req.summary().trim()
                : "Approved analytical report generated for " + sample.getSampleCode());

        GeneratedReport saved = reportRepository.save(report);
        sample.setStatus(SampleStatus.COMPLETED);

        auditService.record(actor, "REPORT_GENERATED", "REPORT", String.valueOf(saved.getId()),
                null, Map.of("reportReference", saved.getReportReference(),
                        "sampleCode", sample.getSampleCode(), "status", "APPROVED"));
        return DtoMapper.toReportResponse(saved);
    }

    @Transactional(readOnly = true)
    public byte[] downloadReportPdf(Long id) {
        GeneratedReport report = findByIdOrThrow(id);
        enforceViewerAccess(report);
        List<TestResult> results = resultRepository.findByAssignmentIdOrderByParameterIdAsc(report.getAssignment().getId());
        String orgName = settingRepository.findBySettingKey("organization_name")
                .map(AppSetting::getSettingValue)
                .orElse("LabSure Analytical Services (Demo)");
        return pdfReportService.buildReportPdf(report, results, orgName);
    }

    public GeneratedReport findByIdOrThrow(Long id) {
        return reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with ID: " + id));
    }

    private void enforceViewerAccess(GeneratedReport report) {
        User current = currentUserService.getCurrentUser();
        boolean viewerOnly = currentUserService.hasRole(current, RoleName.VIEWER)
                && !currentUserService.hasRole(current, RoleName.ADMIN)
                && !currentUserService.hasRole(current, RoleName.REVIEWER);
        if (viewerOnly && report.getReportStatus() != ReportStatus.APPROVED) {
            throw new AccessDeniedException("Viewers can only access approved laboratory reports");
        }
    }

    private String generateUniqueReference() {
        String prefixSetting = settingRepository.findBySettingKey("report_ref_prefix")
                .map(AppSetting::getSettingValue)
                .filter(s -> !s.isBlank())
                .orElse("RPT");
        String prefix = prefixSetting.trim().toUpperCase() + "-" + Year.now().getValue() + "-";
        List<String> existing = reportRepository.findReferencesByPrefixDesc(prefix);
        int nextSeq = 1;
        if (!existing.isEmpty()) {
            try {
                nextSeq = Integer.parseInt(existing.get(0).substring(prefix.length())) + 1;
            } catch (NumberFormatException ignored) {
                nextSeq = existing.size() + 1;
            }
        }
        String candidate = String.format("%s%04d", prefix, nextSeq);
        while (reportRepository.findByReportReference(candidate).isPresent()) {
            nextSeq++;
            candidate = String.format("%s%04d", prefix, nextSeq);
        }
        return candidate;
    }
}
