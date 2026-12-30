package com.labsure.lims.repository;

import com.labsure.lims.entity.GeneratedReport;
import com.labsure.lims.entity.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface GeneratedReportRepository extends JpaRepository<GeneratedReport, Long> {
    List<GeneratedReport> findAllByOrderByGeneratedAtDesc();
    List<GeneratedReport> findByReportStatusOrderByGeneratedAtDesc(ReportStatus status);
    List<GeneratedReport> findBySampleIdOrderByGeneratedAtDesc(Long sampleId);
    Optional<GeneratedReport> findByReportReference(String reportReference);
    boolean existsByAssignmentIdAndReportStatus(Long assignmentId, ReportStatus status);

    @Query("SELECT r.reportReference FROM GeneratedReport r WHERE r.reportReference LIKE CONCAT(:prefix, '%') ORDER BY r.reportReference DESC")
    List<String> findReferencesByPrefixDesc(@Param("prefix") String prefix);
}
