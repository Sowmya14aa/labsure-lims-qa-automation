package com.labsure.lims.dto;

import java.util.List;

public record TestCategoryDto(
        Long id,
        String code,
        String name,
        String description,
        boolean active,
        List<TestParameterDto> parameters
) {}
