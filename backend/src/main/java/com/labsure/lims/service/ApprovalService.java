package com.labsure.lims.service;

import com.labsure.lims.dto.ApprovalDecisionRequest;
import com.labsure.lims.dto.ApprovalResponse;
import com.labsure.lims.entity.*;
import com.labsure.lims.exception.BusinessRuleException;
import com.labsure.lims.repository.ResultApprovalRepository;
import com.labsure.lims.repository.TestResultRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class ApprovalService {

    private final ResultApprovalRepository approvalRepository;
    private final AssignmentService assignmentService;
    private final TestResultRepository resultRepository;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;

    public ApprovalService(ResultApprovalRepository approvalRepository,
                           AssignmentService assignmentService,
                           TestResultRepository resultRepository,
                           CurrentUserService currentUserService,
                           AuditService auditService) {
        this.approvalRepository = approvalRepository;
        this.assignmentService = assignmentService;
        this.resultRepository = resultRepository;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ApprovalResponse> listApprovals() {
        return approvalRepository.findAllByOrderByDecidedAtDesc().stream()
                .map(DtoMapper::toApprovalResponse).toList();
    }

    @Transactional
    public ApprovalResponse approve(Long assignmentId, ApprovalDecisionRequest req) {
        return decide(assignmentId, ApprovalDecision.APPROVED, req);
    }

    @Transactional
    public ApprovalResponse reject(Long assignmentId, ApprovalDecisionRequest req) {
        if (req == null || req.rejectionReason() == null || req.rejectionReason().trim().isEmpty()) {
            throw new BusinessRuleException("A rejection reason is mandatory when rejecting test results");
        }
        return decide(assignmentId, ApprovalDecision.REJECTED, req);
    }

    private ApprovalResponse decide(Long assignmentId, ApprovalDecision decision, ApprovalDecisionRequest req) {
        SampleAssignment assignment = assignmentService.findByIdOrThrow(assignmentId);
        List<TestResult> results = resultRepository.findByAssignmentIdOrderByParameterIdAsc(assignmentId);
        if (results.isEmpty()) {
            throw new BusinessRuleException("Cannot review assignment: no test results exist");
        }

        Sample sample = assignment.getSample();
        if (sample.getStatus() != SampleStatus.SUBMITTED_FOR_REVIEW) {
            throw new BusinessRuleException("Only samples in SUBMITTED_FOR_REVIEW status can be reviewed (current: " + sample.getStatus() + ")");
        }

        User reviewer = currentUserService.getCurrentUser();

        // Segregation of duties: technician can NEVER approve/reject their own submitted results
        boolean selfSubmitted = results.stream().anyMatch(r -> r.getEnteredBy().getId().equals(reviewer.getId()))
                || assignment.getTechnician().getId().equals(reviewer.getId());
        if (selfSubmitted) {
            throw new BusinessRuleException("Segregation of duties violation: technicians cannot approve or reject their own submitted results");
        }

        ResultApproval approval = new ResultApproval();
        approval.setSample(sample);
        approval.setAssignment(assignment);
        approval.setReviewer(reviewer);
        approval.setDecision(decision);
        approval.setRejectionReason(decision == ApprovalDecision.REJECTED ? req.rejectionReason().trim() : null);
        approval.setComments(req != null && req.comments() != null ? req.comments().trim() : null);
        ResultApproval savedApproval = approvalRepository.save(approval);

        if (decision == ApprovalDecision.APPROVED) {
            results.forEach(r -> r.setStatus(ResultStatus.APPROVED));
            assignment.setStatus(AssignmentStatus.COMPLETED);
            sample.setStatus(SampleStatus.APPROVED);
        } else {
            results.forEach(r -> r.setStatus(ResultStatus.REJECTED));
            assignment.setStatus(AssignmentStatus.IN_PROGRESS);
            sample.setStatus(SampleStatus.REJECTED);
        }
        resultRepository.saveAll(results);

        auditService.record(reviewer,
                decision == ApprovalDecision.APPROVED ? "RESULT_APPROVED" : "RESULT_REJECTED",
                "APPROVAL", String.valueOf(savedApproval.getId()),
                Map.of("sampleStatus", SampleStatus.SUBMITTED_FOR_REVIEW.name()),
                Map.of("sampleCode", sample.getSampleCode(),
                        "decision", decision.name(),
                        "rejectionReason", approval.getRejectionReason() != null ? approval.getRejectionReason() : ""));

        return DtoMapper.toApprovalResponse(savedApproval);
    }
}
