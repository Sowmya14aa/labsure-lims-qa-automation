package com.labsure.lims.repository;

import com.labsure.lims.entity.TestParameter;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TestParameterRepository extends JpaRepository<TestParameter, Long> {
    Optional<TestParameter> findByParameterCode(String parameterCode);
    List<TestParameter> findByCategoryIdOrderByIdAsc(Long categoryId);
}
