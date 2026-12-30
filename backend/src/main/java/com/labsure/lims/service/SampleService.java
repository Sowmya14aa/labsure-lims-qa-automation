package com.labsure.lims.service;

import com.labsure.lims.dto.PageResponse;
import com.labsure.lims.dto.SampleRequest;
import com.labsure.lims.dto.SampleResponse;
import com.labsure.lims.entity.*;
import com.labsure.lims.exception.BusinessRuleException;
import com.labsure.lims.exception.DuplicateResourceException;
import com.labsure.lims.exception.ResourceNotFoundException;
import com.labsure.lims.repository.AppSettingRepository;
import com.labsure.lims.repository.LaboratoryRepository;
import com.labsure.lims.repository.SampleRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SampleService {

    private final SampleRepository sampleRepository;
    private final LaboratoryRepository laboratoryRepository;
    private final AppSettingRepository settingRepository;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;

    public SampleService(SampleRepository sampleRepository,
                         LaboratoryRepository laboratoryRepository,
                         AppSettingRepository settingRepository,
                         CurrentUserService currentUserService,
                         AuditService auditService) {
        this.sampleRepository = sampleRepository;
        this.laboratoryRepository = laboratoryRepository;
        this.settingRepository = settingRepository;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public PageResponse<SampleResponse> searchSamples(String search,
                                                      String sampleType,
                                                      SampleStatus status,
                                                      LocalDate fromDate,
                                                      LocalDate toDate,
                                                      boolean includeArchived,
                                                      int page,
                                                      int size) {
        Specification<Sample> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (!includeArchived) {
                predicates.add(cb.isFalse(root.get("archived")));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("sampleCode")), pattern),
                        cb.like(cb.lower(root.get("sampleName")), pattern),
                        cb.like(cb.lower(root.get("clientReference")), pattern)
                ));
            }
            if (sampleType != null && !sampleType.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("sampleType")), sampleType.trim().toLowerCase()));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (fromDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("receivedDate"), fromDate));
            }
            if (toDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("receivedDate"), toDate));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        int safePage = Math.max(0, page);
        int safeSize = Math.min(100, Math.max(1, size));
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Sample> result = sampleRepository.findAll(spec, pageable);
        List<SampleResponse> items = result.getContent().stream().map(DtoMapper::toSampleResponse).toList();
        return new PageResponse<>(items, result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(), result.isLast());
    }

    @Transactional(readOnly = true)
    public SampleResponse getSampleById(Long id) {
        Sample sample = findByIdOrThrow(id);
        return DtoMapper.toSampleResponse(sample);
    }

    @Transactional(readOnly = true)
    public SampleResponse getSampleByCode(String sampleCode) {
        Sample sample = sampleRepository.findBySampleCode(sampleCode)
                .orElseThrow(() -> new ResourceNotFoundException("Sample not found with code: " + sampleCode));
        return DtoMapper.toSampleResponse(sample);
    }

    @Transactional
    public SampleResponse registerSample(SampleRequest req) {
        String name = req.sampleName().trim();
        String type = req.sampleType().trim();
        String client = req.clientReference().trim();

        boolean duplicate = sampleRepository
                .existsBySampleNameIgnoreCaseAndSampleTypeIgnoreCaseAndClientReferenceIgnoreCaseAndReceivedDate(
                        name, type, client, req.receivedDate());
        if (duplicate) {
            throw new DuplicateResourceException(
                    "Duplicate sample submission: a sample with the same name, type, client reference, and received date already exists.");
        }

        Laboratory lab = laboratoryRepository.findById(req.laboratoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Laboratory not found with ID: " + req.laboratoryId()));
        if (!lab.isActive()) {
            throw new BusinessRuleException("Cannot register sample into an inactive laboratory");
        }

        User actor = currentUserService.getCurrentUser();
        Sample sample = new Sample();
        sample.setSampleCode(generateUniqueSampleCode());
        sample.setSampleName(name);
        sample.setSampleType(type);
        sample.setClientReference(client);
        sample.setReceivedDate(req.receivedDate());
        sample.setDescription(req.description() != null ? req.description().trim() : null);
        sample.setPriority(req.priority());
        sample.setStatus(SampleStatus.REGISTERED);
        sample.setLaboratory(lab);
        sample.setRegisteredBy(actor);
        sample.setArchived(false);

        Sample saved = sampleRepository.save(sample);
        auditService.record(actor, "SAMPLE_CREATED", "SAMPLE", String.valueOf(saved.getId()),
                null, snapshot(saved));
        return DtoMapper.toSampleResponse(saved);
    }

    @Transactional
    public SampleResponse updateSample(Long id, SampleRequest req) {
        Sample sample = findByIdOrThrow(id);
        if (sample.getStatus() == SampleStatus.COMPLETED) {
            throw new BusinessRuleException("Completed samples cannot be modified");
        }

        String name = req.sampleName().trim();
        String type = req.sampleType().trim();
        String client = req.clientReference().trim();

        boolean keyChanged = !sample.getSampleName().equalsIgnoreCase(name)
                || !sample.getSampleType().equalsIgnoreCase(type)
                || !sample.getClientReference().equalsIgnoreCase(client)
                || !sample.getReceivedDate().equals(req.receivedDate());
        if (keyChanged && sampleRepository
                .existsBySampleNameIgnoreCaseAndSampleTypeIgnoreCaseAndClientReferenceIgnoreCaseAndReceivedDate(
                        name, type, client, req.receivedDate())) {
            throw new DuplicateResourceException("Another sample already matches the updated details.");
        }

        Laboratory lab = laboratoryRepository.findById(req.laboratoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Laboratory not found with ID: " + req.laboratoryId()));

        Map<String, Object> before = snapshot(sample);
        sample.setSampleName(name);
        sample.setSampleType(type);
        sample.setClientReference(client);
        sample.setReceivedDate(req.receivedDate());
        sample.setDescription(req.description() != null ? req.description().trim() : null);
        sample.setPriority(req.priority());
        sample.setLaboratory(lab);

        Sample saved = sampleRepository.save(sample);
        User actor = currentUserService.getCurrentUser();
        auditService.record(actor, "SAMPLE_UPDATED", "SAMPLE", String.valueOf(saved.getId()),
                before, snapshot(saved));
        return DtoMapper.toSampleResponse(saved);
    }

    @Transactional
    public void archiveSample(Long id) {
        Sample sample = findByIdOrThrow(id);
        if (sample.isArchived()) {
            return;
        }
        Map<String, Object> before = snapshot(sample);
        sample.setArchived(true);
        sampleRepository.save(sample);

        User actor = currentUserService.getCurrentUser();
        auditService.record(actor, "SAMPLE_ARCHIVED", "SAMPLE", String.valueOf(sample.getId()),
                before, snapshot(sample));
    }

    @Transactional(readOnly = true)
    public List<String> getDistinctSampleTypes() {
        return sampleRepository.findDistinctSampleTypes();
    }

    public Sample findByIdOrThrow(Long id) {
        return sampleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sample not found with ID: " + id));
    }

    private String generateUniqueSampleCode() {
        String idPrefix = settingRepository.findBySettingKey("sample_id_prefix")
                .map(AppSetting::getSettingValue)
                .filter(s -> !s.isBlank())
                .orElse("LS");
        String prefix = idPrefix.trim().toUpperCase() + "-" + Year.now().getValue() + "-";
        List<String> existing = sampleRepository.findSampleCodesByPrefixDesc(prefix);
        int nextSeq = 1;
        if (!existing.isEmpty()) {
            String latest = existing.get(0);
            String numPart = latest.substring(prefix.length());
            try {
                nextSeq = Integer.parseInt(numPart) + 1;
            } catch (NumberFormatException ignored) {
                nextSeq = existing.size() + 1;
            }
        }
        String candidate = String.format("%s%04d", prefix, nextSeq);
        while (sampleRepository.existsBySampleCode(candidate)) {
            nextSeq++;
            candidate = String.format("%s%04d", prefix, nextSeq);
        }
        return candidate;
    }

    private Map<String, Object> snapshot(Sample s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("sampleCode", s.getSampleCode());
        m.put("sampleName", s.getSampleName());
        m.put("sampleType", s.getSampleType());
        m.put("clientReference", s.getClientReference());
        m.put("priority", s.getPriority().name());
        m.put("status", s.getStatus().name());
        m.put("archived", s.isArchived());
        m.put("laboratory", s.getLaboratory().getLabCode());
        return m;
    }
}
