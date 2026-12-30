package com.labsure.lims.controller;

import com.labsure.lims.dto.AuditLogResponse;
import com.labsure.lims.dto.PageResponse;
import com.labsure.lims.entity.AuditLog;
import com.labsure.lims.repository.AuditLogRepository;
import com.labsure.lims.service.DtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
@Tag(name = "Audit Logs", description = "Immutable activity history and audit trail")
public class AuditLogController {

    private final AuditLogRepository auditLogRepository;

    public AuditLogController(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'REVIEWER')")
    @Operation(summary = "Search and paginate audit log entries (Admin/Reviewer)")
    public ResponseEntity<PageResponse<AuditLogResponse>> list(
            @RequestParam(required = false) String entityName,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String username,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Specification<AuditLog> spec = (root, query, cb) -> {
            List<Predicate> preds = new ArrayList<>();
            if (entityName != null && !entityName.isBlank()) {
                preds.add(cb.equal(cb.upper(root.get("entityName")), entityName.trim().toUpperCase()));
            }
            if (action != null && !action.isBlank()) {
                preds.add(cb.like(cb.upper(root.get("action")), "%" + action.trim().toUpperCase() + "%"));
            }
            if (username != null && !username.isBlank()) {
                preds.add(cb.like(cb.lower(root.get("username")), "%" + username.trim().toLowerCase() + "%"));
            }
            return cb.and(preds.toArray(new Predicate[0]));
        };

        Page<AuditLog> result = auditLogRepository.findAll(spec,
                PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)),
                        Sort.by(Sort.Direction.DESC, "createdAt")));

        List<AuditLogResponse> content = result.getContent().stream().map(DtoMapper::toAuditLogResponse).toList();
        return ResponseEntity.ok(new PageResponse<>(content, result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(), result.isLast()));
    }
}
