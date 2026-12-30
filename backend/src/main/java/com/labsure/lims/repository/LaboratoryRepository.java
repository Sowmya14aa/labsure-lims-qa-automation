package com.labsure.lims.repository;

import com.labsure.lims.entity.Laboratory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LaboratoryRepository extends JpaRepository<Laboratory, Long> {
    Optional<Laboratory> findByLabCode(String labCode);
    List<Laboratory> findByActiveTrueOrderByNameAsc();
}
