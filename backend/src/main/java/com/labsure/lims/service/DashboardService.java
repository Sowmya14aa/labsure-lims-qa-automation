package com.labsure.lims.service;

import com.labsure.lims.dto.AuditLogResponse;
import com.labsure.lims.dto.DashboardSummaryResponse;
import com.labsure.lims.entity.AssignmentStatus;
import com.labsure.lims.entity.ResultStatus;
import com.labsure.lims.entity.SampleStatus;
import com.labsure.lims.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class DashboardService {

    private final SampleRepository sampleRepository;
    private final SampleAssignmentRepository assignmentRepository;
    private final TestResultRepository resultRepository;
    private final GeneratedReportRepository reportRepository;
    private final AuditLogRepository auditLogRepository;

    public DashboardService(SampleRepository sampleRepository,
                            SampleAssignmentRepository assignmentRepository,
                            TestResultRepository resultRepository,
                            GeneratedReportRepository reportRepository,
                            AuditLogRepository auditLogRepository) {
        this.sampleRepository = sampleRepository;
        this.assignmentRepository = assignmentRepository;
        this.resultRepository = resultRepository;
        this.reportRepository = reportRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {
        long totalSamples = sampleRepository.countByArchivedFalse();
        long pending = sampleRepository.countByStatusAndArchivedFalse(SampleStatus.REGISTERED);
        long assigned = sampleRepository.countByStatusAndArchivedFalse(SampleStatus.ASSIGNED);
        long inProgress = sampleRepository.countByStatusAndArchivedFalse(SampleStatus.IN_PROGRESS);
        long submitted = resultRepository.countByStatus(ResultStatus.SUBMITTED_FOR_REVIEW);
        long approved = resultRepository.countByStatus(ResultStatus.APPROVED);
        long rejected = resultRepository.countByStatus(ResultStatus.REJECTED);
        long completed = sampleRepository.countByStatusAndArchivedFalse(SampleStatus.COMPLETED);
        long reports = reportRepository.count();

        Map<String, Long> statusDistribution = new LinkedHashMap<>();
        for (SampleStatus st : SampleStatus.values()) {
            statusDistribution.put(st.name(), 0L);
        }
        for (Object[] row : sampleRepository.countGroupedByStatus()) {
            statusDistribution.put(((SampleStatus) row[0]).name(), (Long) row[1]);
        }

        // Monthly registration series from actual DB received_date values
        Map<YearMonth, Long> byMonth = new TreeMap<>();
        for (LocalDate d : sampleRepository.findAllReceivedDates()) {
            YearMonth ym = YearMonth.from(d);
            byMonth.merge(ym, 1L, Long::sum);
        }
        DateTimeFormatter monthFmt = DateTimeFormatter.ofPattern("MMM yyyy");
        List<DashboardSummaryResponse.MonthlyCount> monthly = byMonth.entrySet().stream()
                .map(e -> new DashboardSummaryResponse.MonthlyCount(e.getKey().format(monthFmt), e.getValue()))
                .toList();

        // Technician workload aggregation
        Map<Long, long[]> workloadMap = new LinkedHashMap<>();
        Map<Long, String> techNames = new HashMap<>();
        for (Object[] row : assignmentRepository.getTechnicianWorkloadStats()) {
            Long techId = (Long) row[0];
            String techName = (String) row[1];
            AssignmentStatus st = (AssignmentStatus) row[2];
            long count = (Long) row[3];
            techNames.put(techId, techName);
            long[] counts = workloadMap.computeIfAbsent(techId, k -> new long[4]);
            if (st == AssignmentStatus.ASSIGNED || st == AssignmentStatus.IN_PROGRESS) counts[0] += count;
            else if (st == AssignmentStatus.SUBMITTED) counts[1] += count;
            else if (st == AssignmentStatus.COMPLETED) counts[2] += count;
            counts[3] += count;
        }
        List<DashboardSummaryResponse.TechnicianWorkload> workload = workloadMap.entrySet().stream()
                .map(e -> new DashboardSummaryResponse.TechnicianWorkload(
                        e.getKey(), techNames.get(e.getKey()),
                        e.getValue()[0], e.getValue()[1], e.getValue()[2], e.getValue()[3]))
                .toList();

        List<AuditLogResponse> recent = auditLogRepository.findTop15ByOrderByCreatedAtDesc().stream()
                .map(DtoMapper::toAuditLogResponse).toList();

        return new DashboardSummaryResponse(
                totalSamples, pending, assigned, inProgress,
                submitted, approved, rejected, completed, reports,
                statusDistribution, monthly, workload, recent
        );
    }
}
