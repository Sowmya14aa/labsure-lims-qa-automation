package com.labsure.lims.repository;

import com.labsure.lims.entity.ApprovalDecision;
import com.labsure.lims.entity.ResultApproval;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ResultApprovalRepository extends JpaRepository<ResultApproval, Long> {
    List<ResultApproval> findAllByOrderByDecidedAtDesc();
    List<ResultApproval> findBySampleIdOrderByDecidedAtDesc(Long sampleId);
    List<ResultApproval> findByAssignmentIdOrderByDecidedAtDesc(Long assignmentId);
    Optional<ResultApproval> findFirstByAssignmentIdOrderByDecidedAtDesc(Long assignmentId);
    long countByDecision(ApprovalDecision decision);
}
