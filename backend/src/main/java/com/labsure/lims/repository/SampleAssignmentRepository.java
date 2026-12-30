package com.labsure.lims.repository;

import com.labsure.lims.entity.AssignmentStatus;
import com.labsure.lims.entity.SampleAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface SampleAssignmentRepository extends JpaRepository<SampleAssignment, Long> {
    List<SampleAssignment> findAllByOrderByCreatedAtDesc();
    List<SampleAssignment> findByTechnicianIdOrderByCreatedAtDesc(Long technicianId);
    List<SampleAssignment> findBySampleIdOrderByCreatedAtDesc(Long sampleId);
    List<SampleAssignment> findByStatusOrderByUpdatedAtDesc(AssignmentStatus status);

    @Query("SELECT sa.technician.id, sa.technician.fullName, sa.status, COUNT(sa) " +
           "FROM SampleAssignment sa GROUP BY sa.technician.id, sa.technician.fullName, sa.status")
    List<Object[]> getTechnicianWorkloadStats();
}
