package com.labsure.lims.service;

import com.labsure.lims.dto.*;
import com.labsure.lims.entity.*;
import java.util.List;

public final class DtoMapper {

    private DtoMapper() {}

    public static UserDto toUserDto(User u) {
        List<String> roles = u.getRoles().stream()
                .map(r -> r.getName().name())
                .sorted()
                .toList();
        return new UserDto(u.getId(), u.getUsername(), u.getEmail(), u.getFullName(),
                u.getDepartment(), u.isActive(), roles, u.getCreatedAt());
    }

    public static SampleResponse toSampleResponse(Sample s) {
        return new SampleResponse(
                s.getId(), s.getSampleCode(), s.getSampleName(), s.getSampleType(),
                s.getClientReference(), s.getReceivedDate(), s.getDescription(),
                s.getPriority(), s.getStatus(),
                s.getLaboratory().getId(), s.getLaboratory().getName(), s.getLaboratory().getLabCode(),
                s.getRegisteredBy().getId(), s.getRegisteredBy().getFullName(),
                s.isArchived(), s.getCreatedAt(), s.getUpdatedAt()
        );
    }

    public static AssignmentResponse toAssignmentResponse(SampleAssignment a) {
        return new AssignmentResponse(
                a.getId(),
                a.getSample().getId(), a.getSample().getSampleCode(), a.getSample().getSampleName(), a.getSample().getStatus().name(),
                a.getTechnician().getId(), a.getTechnician().getFullName(),
                a.getAssignedBy().getId(), a.getAssignedBy().getFullName(),
                a.getCategory().getId(), a.getCategory().getCode(), a.getCategory().getName(),
                a.getAssignedDate(), a.getDueDate(), a.getStatus(), a.getNotes(),
                a.getCreatedAt(), a.getUpdatedAt()
        );
    }

    public static TestResultResponse toTestResultResponse(TestResult r) {
        TestParameter p = r.getParameter();
        return new TestResultResponse(
                r.getId(),
                r.getSample().getId(), r.getSample().getSampleCode(), r.getSample().getSampleName(),
                r.getAssignment().getId(),
                r.getCategory().getId(), r.getCategory().getName(),
                p.getId(), p.getParameterCode(), p.getName(),
                r.getUnit() != null ? r.getUnit() : p.getUnit(),
                p.getReferenceText(), p.getReferenceMin(), p.getReferenceMax(),
                r.getMeasuredValue(), r.getNumericValue(),
                r.getFlag(), r.getStatus(), r.getRemarks(),
                r.getEnteredBy().getId(), r.getEnteredBy().getFullName(),
                r.getSubmittedAt(), r.getUpdatedAt()
        );
    }

    public static ApprovalResponse toApprovalResponse(ResultApproval a) {
        return new ApprovalResponse(
                a.getId(),
                a.getSample().getId(), a.getSample().getSampleCode(), a.getSample().getSampleName(),
                a.getAssignment().getId(),
                a.getReviewer().getId(), a.getReviewer().getFullName(),
                a.getDecision(), a.getRejectionReason(), a.getComments(), a.getDecidedAt()
        );
    }

    public static ReportResponse toReportResponse(GeneratedReport r) {
        return new ReportResponse(
                r.getId(), r.getReportReference(),
                r.getSample().getId(), r.getSample().getSampleCode(), r.getSample().getSampleName(),
                r.getAssignment().getId(), r.getAssignment().getCategory().getName(),
                r.getApproval() != null ? r.getApproval().getId() : null,
                r.getApproval() != null ? r.getApproval().getReviewer().getFullName() : null,
                r.getGeneratedBy().getId(), r.getGeneratedBy().getFullName(),
                r.getReportStatus(), r.getSummary(), r.getGeneratedAt()
        );
    }

    public static AuditLogResponse toAuditLogResponse(AuditLog a) {
        return new AuditLogResponse(
                a.getId(),
                a.getUser() != null ? a.getUser().getId() : null,
                a.getUsername(), a.getAction(), a.getEntityName(), a.getEntityId(),
                a.getPreviousValue(), a.getUpdatedValue(), a.getIpAddress(), a.getCreatedAt()
        );
    }

    public static LaboratoryDto toLaboratoryDto(Laboratory l) {
        return new LaboratoryDto(l.getId(), l.getLabCode(), l.getName(), l.getLocation(), l.getSpecialty(), l.isActive());
    }

    public static TestParameterDto toParameterDto(TestParameter p) {
        return new TestParameterDto(
                p.getId(), p.getCategory().getId(), p.getParameterCode(), p.getName(), p.getUnit(),
                p.getReferenceMin(), p.getReferenceMax(), p.getReferenceText(), p.getDataType(), p.isMandatory()
        );
    }

    public static SettingDto toSettingDto(AppSetting s) {
        return new SettingDto(
                s.getId(), s.getSettingKey(), s.getSettingValue(), s.getDescription(),
                s.getUpdatedBy() != null ? s.getUpdatedBy().getUsername() : "SYSTEM",
                s.getUpdatedAt()
        );
    }
}
