package com.labsure.lims.dto;

import com.labsure.lims.entity.ResultFlag;
import com.labsure.lims.entity.ResultStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record TestResultResponse(
        Long id,
        Long sampleId,
        String sampleCode,
        String sampleName,
        Long assignmentId,
        Long categoryId,
        String categoryName,
        Long parameterId,
        String parameterCode,
        String parameterName,
        String unit,
        String referenceText,
        BigDecimal referenceMin,
        BigDecimal referenceMax,
        String measuredValue,
        BigDecimal numericValue,
        ResultFlag flag,
        ResultStatus status,
        String remarks,
        Long enteredById,
        String enteredByName,
        Instant submittedAt,
        Instant updatedAt
) {}
