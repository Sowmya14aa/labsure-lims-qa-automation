package com.labsure.lims.service;

import com.labsure.lims.dto.TestResultRequest;
import com.labsure.lims.dto.TestResultResponse;
import com.labsure.lims.entity.*;
import com.labsure.lims.exception.BusinessRuleException;
import com.labsure.lims.exception.ResourceNotFoundException;
import com.labsure.lims.repository.TestParameterRepository;
import com.labsure.lims.repository.TestResultRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class TestResultService {

    private final TestResultRepository resultRepository;
    private final AssignmentService assignmentService;
    private final TestParameterRepository parameterRepository;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;

    public TestResultService(TestResultRepository resultRepository,
                             AssignmentService assignmentService,
                             TestParameterRepository parameterRepository,
                             CurrentUserService currentUserService,
                             AuditService auditService) {
        this.resultRepository = resultRepository;
        this.assignmentService = assignmentService;
        this.parameterRepository = parameterRepository;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<TestResultResponse> listResults(Long assignmentId, Long sampleId, ResultStatus status) {
        List<TestResult> results;
        if (assignmentId != null) {
            results = resultRepository.findByAssignmentIdOrderByParameterIdAsc(assignmentId);
        } else if (sampleId != null) {
            results = resultRepository.findBySampleIdOrderByParameterIdAsc(sampleId);
        } else if (status != null) {
            results = resultRepository.findByStatusOrderByUpdatedAtDesc(status);
        } else {
            results = resultRepository.findAllByOrderByUpdatedAtDesc();
        }
        return results.stream().map(DtoMapper::toTestResultResponse).toList();
    }

    @Transactional
    public TestResultResponse saveResult(TestResultRequest req) {
        SampleAssignment assignment = assignmentService.findByIdOrThrow(req.assignmentId());
        User actor = currentUserService.getCurrentUser();
        boolean isAdmin = currentUserService.hasRole(actor, RoleName.ADMIN);
        if (!isAdmin && !assignment.getTechnician().getId().equals(actor.getId())) {
            throw new BusinessRuleException("Only the assigned technician can enter test results for this assignment");
        }

        TestParameter param = parameterRepository.findById(req.parameterId())
                .orElseThrow(() -> new ResourceNotFoundException("Test parameter not found with ID: " + req.parameterId()));
        if (!param.getCategory().getId().equals(assignment.getCategory().getId())) {
            throw new BusinessRuleException("Parameter '" + param.getName() + "' does not belong to category '" + assignment.getCategory().getName() + "'");
        }

        TestResult existing = resultRepository.findByAssignmentIdAndParameterId(assignment.getId(), param.getId())
                .orElse(null);

        if (existing != null && existing.getStatus() == ResultStatus.APPROVED) {
            throw new BusinessRuleException("Approved test results cannot be modified silently");
        }

        BigDecimal numericVal = null;
        ResultFlag flag = ResultFlag.INFO;
        String trimmed = req.measuredValue().trim();
        if ("NUMERIC".equalsIgnoreCase(param.getDataType())) {
            try {
                numericVal = new BigDecimal(trimmed);
            } catch (NumberFormatException ex) {
                throw new BusinessRuleException("Parameter '" + param.getName() + "' requires a valid numeric value");
            }
            flag = evaluateFlag(numericVal, param.getReferenceMin(), param.getReferenceMax());
        }

        String previousValue = existing != null ? existing.getMeasuredValue() : null;
        TestResult entity = existing != null ? existing : new TestResult();
        entity.setSample(assignment.getSample());
        entity.setAssignment(assignment);
        entity.setCategory(assignment.getCategory());
        entity.setParameter(param);
        entity.setEnteredBy(actor);
        entity.setMeasuredValue(trimmed);
        entity.setNumericValue(numericVal);
        entity.setUnit(param.getUnit());
        entity.setFlag(flag);
        entity.setStatus(ResultStatus.DRAFT);
        entity.setRemarks(req.remarks() != null ? req.remarks().trim() : null);

        TestResult saved = resultRepository.save(entity);

        if (assignment.getStatus() == AssignmentStatus.ASSIGNED) {
            assignment.setStatus(AssignmentStatus.IN_PROGRESS);
        }
        Sample sample = assignment.getSample();
        if (sample.getStatus() == SampleStatus.ASSIGNED || sample.getStatus() == SampleStatus.REJECTED) {
            sample.setStatus(SampleStatus.IN_PROGRESS);
        }

        auditService.record(actor, existing == null ? "RESULT_RECORDED" : "RESULT_UPDATED",
                "TEST_RESULT", String.valueOf(saved.getId()),
                previousValue != null ? Map.of("measuredValue", previousValue) : null,
                Map.of("sampleCode", sample.getSampleCode(), "parameter", param.getParameterCode(),
                        "measuredValue", trimmed, "flag", flag.name()));
        return DtoMapper.toTestResultResponse(saved);
    }

    @Transactional
    public TestResultResponse updateResult(Long id, TestResultRequest req) {
        TestResult result = resultRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Test result not found with ID: " + id));
        if (result.getStatus() == ResultStatus.APPROVED) {
            throw new BusinessRuleException("Approved test results cannot be modified silently");
        }
        return saveResult(req);
    }

    @Transactional
    public List<TestResultResponse> submitAssignmentResults(Long assignmentId) {
        SampleAssignment assignment = assignmentService.findByIdOrThrow(assignmentId);
        User actor = currentUserService.getCurrentUser();
        boolean isAdmin = currentUserService.hasRole(actor, RoleName.ADMIN);
        if (!isAdmin && !assignment.getTechnician().getId().equals(actor.getId())) {
            throw new BusinessRuleException("Only the assigned technician can submit results for this assignment");
        }

        List<TestParameter> requiredParams = parameterRepository.findByCategoryIdOrderByIdAsc(assignment.getCategory().getId())
                .stream().filter(TestParameter::isMandatory).toList();
        List<TestResult> results = resultRepository.findByAssignmentIdOrderByParameterIdAsc(assignmentId);

        if (results.isEmpty()) {
            throw new BusinessRuleException("Cannot submit: no test results have been recorded for this assignment");
        }
        for (TestParameter reqParam : requiredParams) {
            boolean present = results.stream().anyMatch(r -> r.getParameter().getId().equals(reqParam.getId())
                    && r.getMeasuredValue() != null && !r.getMeasuredValue().isBlank());
            if (!present) {
                throw new BusinessRuleException("Incomplete results: mandatory parameter '" + reqParam.getName() + "' is missing");
            }
        }

        Instant now = Instant.now();
        for (TestResult r : results) {
            if (r.getStatus() != ResultStatus.APPROVED) {
                r.setStatus(ResultStatus.SUBMITTED_FOR_REVIEW);
                r.setSubmittedAt(now);
            }
        }
        resultRepository.saveAll(results);

        assignment.setStatus(AssignmentStatus.SUBMITTED);
        Sample sample = assignment.getSample();
        sample.setStatus(SampleStatus.SUBMITTED_FOR_REVIEW);

        auditService.record(actor, "RESULTS_SUBMITTED", "ASSIGNMENT", String.valueOf(assignment.getId()),
                Map.of("sampleStatus", "IN_PROGRESS"),
                Map.of("sampleCode", sample.getSampleCode(), "sampleStatus", "SUBMITTED_FOR_REVIEW",
                        "resultCount", results.size()));
        return results.stream().map(DtoMapper::toTestResultResponse).toList();
    }

    @Transactional
    public TestResultResponse submitSingleResult(Long resultId) {
        TestResult result = resultRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Test result not found with ID: " + resultId));
        submitAssignmentResults(result.getAssignment().getId());
        return DtoMapper.toTestResultResponse(result);
    }

    private ResultFlag evaluateFlag(BigDecimal val, BigDecimal min, BigDecimal max) {
        if (min != null && val.compareTo(min) < 0) {
            return ResultFlag.LOW;
        }
        if (max != null && val.compareTo(max) > 0) {
            return ResultFlag.HIGH;
        }
        return ResultFlag.NORMAL;
    }
}
