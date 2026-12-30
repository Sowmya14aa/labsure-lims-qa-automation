package com.labsure.lims.controller;

import com.labsure.lims.dto.LaboratoryDto;
import com.labsure.lims.dto.TestCategoryDto;
import com.labsure.lims.dto.TestParameterDto;
import com.labsure.lims.dto.UserDto;
import com.labsure.lims.entity.TestCategory;
import com.labsure.lims.repository.LaboratoryRepository;
import com.labsure.lims.repository.TestCategoryRepository;
import com.labsure.lims.repository.TestParameterRepository;
import com.labsure.lims.service.DtoMapper;
import com.labsure.lims.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reference")
@Tag(name = "Reference Data", description = "Laboratories, test categories, parameters, and active technicians")
public class ReferenceController {

    private final LaboratoryRepository laboratoryRepository;
    private final TestCategoryRepository categoryRepository;
    private final TestParameterRepository parameterRepository;
    private final UserService userService;

    public ReferenceController(LaboratoryRepository laboratoryRepository,
                               TestCategoryRepository categoryRepository,
                               TestParameterRepository parameterRepository,
                               UserService userService) {
        this.laboratoryRepository = laboratoryRepository;
        this.categoryRepository = categoryRepository;
        this.parameterRepository = parameterRepository;
        this.userService = userService;
    }

    @GetMapping("/laboratories")
    @Operation(summary = "List active laboratories")
    public ResponseEntity<List<LaboratoryDto>> laboratories() {
        return ResponseEntity.ok(laboratoryRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(DtoMapper::toLaboratoryDto).toList());
    }

    @GetMapping("/categories")
    @Operation(summary = "List active test categories with their synthetic parameters")
    public ResponseEntity<List<TestCategoryDto>> categories() {
        List<TestCategory> cats = categoryRepository.findByActiveTrueOrderByNameAsc();
        List<TestCategoryDto> dtos = cats.stream().map(c -> {
            List<TestParameterDto> params = parameterRepository.findByCategoryIdOrderByIdAsc(c.getId()).stream()
                    .map(DtoMapper::toParameterDto).toList();
            return new TestCategoryDto(c.getId(), c.getCode(), c.getName(), c.getDescription(), c.isActive(), params);
        }).toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/technicians")
    @Operation(summary = "List active laboratory technicians for sample assignment")
    public ResponseEntity<List<UserDto>> technicians() {
        return ResponseEntity.ok(userService.listActiveTechnicians());
    }
}
