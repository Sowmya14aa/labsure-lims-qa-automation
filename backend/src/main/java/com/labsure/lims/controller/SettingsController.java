package com.labsure.lims.controller;

import com.labsure.lims.dto.SettingDto;
import com.labsure.lims.dto.UpdateSettingRequest;
import com.labsure.lims.entity.AppSetting;
import com.labsure.lims.entity.User;
import com.labsure.lims.exception.ResourceNotFoundException;
import com.labsure.lims.repository.AppSettingRepository;
import com.labsure.lims.service.AuditService;
import com.labsure.lims.service.CurrentUserService;
import com.labsure.lims.service.DtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/settings")
@Tag(name = "Settings", description = "Application configuration settings (Admin only for updates)")
public class SettingsController {

    private final AppSettingRepository settingRepository;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;

    public SettingsController(AppSettingRepository settingRepository,
                              CurrentUserService currentUserService,
                              AuditService auditService) {
        this.settingRepository = settingRepository;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all application settings (Admin only)")
    public ResponseEntity<List<SettingDto>> list() {
        return ResponseEntity.ok(settingRepository.findAllByOrderBySettingKeyAsc().stream()
                .map(DtoMapper::toSettingDto).toList());
    }

    @PutMapping("/{key}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update an application setting value (Admin only)")
    public ResponseEntity<SettingDto> update(@PathVariable String key, @Valid @RequestBody UpdateSettingRequest request) {
        AppSetting setting = settingRepository.findBySettingKey(key)
                .orElseThrow(() -> new ResourceNotFoundException("Setting not found: " + key));
        String prev = setting.getSettingValue();
        User actor = currentUserService.getCurrentUser();
        setting.setSettingValue(request.value().trim());
        setting.setUpdatedBy(actor);
        AppSetting saved = settingRepository.save(setting);

        auditService.record(actor, "SETTING_UPDATED", "SETTING", key,
                Map.of("value", prev), Map.of("value", saved.getSettingValue()));
        return ResponseEntity.ok(DtoMapper.toSettingDto(saved));
    }
}
