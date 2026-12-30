package com.labsure.lims.dto;

import java.math.BigDecimal;

public record TestParameterDto(
        Long id,
        Long categoryId,
        String parameterCode,
        String name,
        String unit,
        BigDecimal referenceMin,
        BigDecimal referenceMax,
        String referenceText,
        String dataType,
        boolean mandatory
) {}
