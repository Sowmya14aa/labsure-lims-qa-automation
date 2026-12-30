package com.labsure.lims.dto;

import java.util.List;
import java.util.Map;

public record DashboardSummaryResponse(
        long totalSamples,
        long pendingSamples,
        long assignedSamples,
        long inProgressSamples,
        long submittedResults,
        long approvedResults,
        long rejectedResults,
        long completedSamples,
        long generatedReports,
        Map<String, Long> statusDistribution,
        List<MonthlyCount> monthlyRegistrations,
        List<TechnicianWorkload> technicianWorkload,
        List<AuditLogResponse> recentActivities
) {
    public record MonthlyCount(String month, long count) {}
    public record TechnicianWorkload(Long technicianId, String technicianName, long active, long submitted, long completed, long total) {}
}
