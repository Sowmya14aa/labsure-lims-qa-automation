package com.labsure.lims.repository;

import com.labsure.lims.entity.TestCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TestCategoryRepository extends JpaRepository<TestCategory, Long> {
    Optional<TestCategory> findByCode(String code);
    List<TestCategory> findByActiveTrueOrderByNameAsc();
}
