package com.labsure.lims.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "test_parameters", indexes = {
        @Index(name = "idx_param_category", columnList = "category_id")
})
public class TestParameter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private TestCategory category;

    @Column(name = "parameter_code", nullable = false, unique = true, length = 40)
    private String parameterCode;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 40)
    private String unit;

    @Column(name = "reference_min", precision = 12, scale = 4)
    private BigDecimal referenceMin;

    @Column(name = "reference_max", precision = 12, scale = 4)
    private BigDecimal referenceMax;

    @Column(name = "reference_text", length = 100)
    private String referenceText;

    @Column(name = "data_type", nullable = false, length = 20)
    private String dataType = "NUMERIC";

    @Column(nullable = false)
    private boolean mandatory = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public TestCategory getCategory() { return category; }
    public void setCategory(TestCategory category) { this.category = category; }
    public String getParameterCode() { return parameterCode; }
    public void setParameterCode(String parameterCode) { this.parameterCode = parameterCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public BigDecimal getReferenceMin() { return referenceMin; }
    public void setReferenceMin(BigDecimal referenceMin) { this.referenceMin = referenceMin; }
    public BigDecimal getReferenceMax() { return referenceMax; }
    public void setReferenceMax(BigDecimal referenceMax) { this.referenceMax = referenceMax; }
    public String getReferenceText() { return referenceText; }
    public void setReferenceText(String referenceText) { this.referenceText = referenceText; }
    public String getDataType() { return dataType; }
    public void setDataType(String dataType) { this.dataType = dataType; }
    public boolean isMandatory() { return mandatory; }
    public void setMandatory(boolean mandatory) { this.mandatory = mandatory; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
