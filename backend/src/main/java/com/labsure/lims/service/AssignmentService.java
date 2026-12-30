package com.labsure.lims.service;

import com.labsure.lims.dto.AssignmentRequest;
import com.labsure.lims.dto.AssignmentResponse;
import com.labsure.lims.entity.*;
import com.labsure.lims.exception.BusinessRuleException;
import com.labsure.lims.exception.ResourceNotFoundException;
import com.labsure.lims.repository.SampleAssignmentRepository;
import com.labsure.lims.repository.TestCategoryRepository;
import com.labsure.lims.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class AssignmentService {

    private final SampleAssignmentRepository assignmentRepository;
    private final SampleService sampleService;
    private final UserRepository userRepository;
    private final TestCategoryRepository categoryRepository;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;

    public AssignmentService(SampleAssignmentRepository assignmentRepository,
                             SampleService sampleService,
                             UserRepository userRepository,
                             TestCategoryRepository categoryRepository,
                             CurrentUserService currentUserService,
                             AuditService auditService) {
        this.assignmentRepository = assignmentRepository;
        this.sampleService = sampleService;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<AssignmentResponse> listAssignments(Long sampleId) {
        User current = currentUserService.getCurrentUser();
        List<SampleAssignment> list;
        if (sampleId != null) {
            list = assignmentRepository.findBySampleIdOrderByCreatedAtDesc(sampleId);
        } else if (currentUserService.hasRole(current, RoleName.ADMIN)
                || currentUserService.hasRole(current, RoleName.REVIEWER)
                || currentUserService.hasRole(current, RoleName.VIEWER)) {
            list = assignmentRepository.findAllByOrderByCreatedAtDesc();
        } else {
            list = assignmentRepository.findByTechnicianIdOrderByCreatedAtDesc(current.getId());
        }
        return list.stream().map(DtoMapper::toAssignmentResponse).toList();
    }

    @Transactional
    public AssignmentResponse assignSample(AssignmentRequest req) {
        Sample sample = sampleService.findByIdOrThrow(req.sampleId());
        if (sample.isArchived()) {
            throw new BusinessRuleException("Cannot assign an archived sample");
        }
        if (sample.getStatus() == SampleStatus.APPROVED || sample.getStatus() == SampleStatus.COMPLETED) {
            throw new BusinessRuleException("Cannot reassign a sample that is already " + sample.getStatus());
        }

        User technician = userRepository.findById(req.technicianId())
                .orElseThrow(() -> new ResourceNotFoundException("Technician not found with ID: " + req.technicianId()));
        boolean isTech = technician.getRoles().stream().anyMatch(r -> r.getName() == RoleName.TECHNICIAN);
        if (!isTech || !technician.isActive()) {
            throw new BusinessRuleException("Selected user must be an active Laboratory Technician");
        }

        TestCategory category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Test category not found with ID: " + req.categoryId()));

        LocalDate assignedDate = req.assignedDate() != null ? req.assignedDate() : LocalDate.now();
        if (req.dueDate() != null && req.dueDate().isBefore(assignedDate)) {
            throw new BusinessRuleException("Due date cannot be earlier than the assigned date");
        }

        User actor = currentUserService.getCurrentUser();
        SampleAssignment assignment = new SampleAssignment();
        assignment.setSample(sample);
        assignment.setTechnician(technician);
        assignment.setAssignedBy(actor);
        assignment.setCategory(category);
        assignment.setAssignedDate(assignedDate);
        assignment.setDueDate(req.dueDate());
        assignment.setStatus(AssignmentStatus.ASSIGNED);
        assignment.setNotes(req.notes() != null ? req.notes().trim() : null);

        SampleAssignment saved = assignmentRepository.save(assignment);

        SampleStatus previousStatus = sample.getStatus();
        sample.setStatus(SampleStatus.ASSIGNED);

        auditService.record(actor, "SAMPLE_ASSIGNED", "ASSIGNMENT", String.valueOf(saved.getId()),
                Map.of("sampleStatus", previousStatus.name()),
                Map.of("sampleCode", sample.getSampleCode(), "technician", technician.getUsername(),
                        "category", category.getCode(), "status", "ASSIGNED"));
        return DtoMapper.toAssignmentResponse(saved);
    }

    @Transactional
    public AssignmentResponse updateStatus(Long id, AssignmentStatus newStatus, String notes) {
        SampleAssignment assignment = findByIdOrThrow(id);
        User actor = currentUserService.getCurrentUser();

        boolean isAdmin = currentUserService.hasRole(actor, RoleName.ADMIN);
        boolean isAssignedTech = assignment.getTechnician().getId().equals(actor.getId());
        if (!isAdmin && !isAssignedTech) {
            throw new BusinessRuleException("Only the assigned technician or an administrator can update this assignment");
        }

        if (assignment.getStatus() == AssignmentStatus.COMPLETED) {
            throw new BusinessRuleException("Completed assignments cannot be modified");
        }

        AssignmentStatus oldStatus = assignment.getStatus();
        assignment.setStatus(newStatus);
        if (notes != null && !notes.isBlank()) {
            assignment.setNotes(notes.trim());
        }

        Sample sample = assignment.getSample();
        if (newStatus == AssignmentStatus.IN_PROGRESS &&
                (sample.getStatus() == SampleStatus.ASSIGNED || sample.getStatus() == SampleStatus.REJECTED)) {
            sample.setStatus(SampleStatus.IN_PROGRESS);
        }

        SampleAssignment saved = assignmentRepository.save(assignment);
        auditService.record(actor, "ASSIGNMENT_STATUS_CHANGED", "ASSIGNMENT", String.valueOf(saved.getId()),
                Map.of("status", oldStatus.name()),
                Map.of("status", newStatus.name(), "sampleCode", sample.getSampleCode()));
        return DtoMapper.toAssignmentResponse(saved);
    }

    public SampleAssignment findByIdOrThrow(Long id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with ID: " + id));
    }
}
