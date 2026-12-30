package com.labsure.lims.repository;

import com.labsure.lims.entity.ResultStatus;
import com.labsure.lims.entity.TestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TestResultRepository extends JpaRepository<TestResult, Long> {
    List<TestResult> findAllByOrderByUpdatedAtDesc();
    List<TestResult> findByAssignmentIdOrderByParameterIdAsc(Long assignmentId);
    List<TestResult> findBySampleIdOrderByParameterIdAsc(Long sampleId);
    List<TestResult> findByStatusOrderByUpdatedAtDesc(ResultStatus status);
    Optional<TestResult> findByAssignmentIdAndParameterId(Long assignmentId, Long parameterId);
    long countByStatus(ResultStatus status);
}
