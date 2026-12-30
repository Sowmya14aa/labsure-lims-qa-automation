package com.labsure.lims.repository;

import com.labsure.lims.entity.Sample;
import com.labsure.lims.entity.SampleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SampleRepository extends JpaRepository<Sample, Long>, JpaSpecificationExecutor<Sample> {
    Optional<Sample> findBySampleCode(String sampleCode);
    boolean existsBySampleCode(String sampleCode);

    boolean existsBySampleNameIgnoreCaseAndSampleTypeIgnoreCaseAndClientReferenceIgnoreCaseAndReceivedDate(
            String sampleName, String sampleType, String clientReference, LocalDate receivedDate);

    long countByArchivedFalse();
    long countByStatusAndArchivedFalse(SampleStatus status);

    @Query("SELECT s.status, COUNT(s) FROM Sample s WHERE s.archived = false GROUP BY s.status")
    List<Object[]> countGroupedByStatus();

    @Query("SELECT s.sampleCode FROM Sample s WHERE s.sampleCode LIKE CONCAT(:prefix, '%') ORDER BY s.sampleCode DESC")
    List<String> findSampleCodesByPrefixDesc(@Param("prefix") String prefix);

    @Query("SELECT DISTINCT s.sampleType FROM Sample s WHERE s.archived = false ORDER BY s.sampleType")
    List<String> findDistinctSampleTypes();

    @Query("SELECT s.receivedDate FROM Sample s WHERE s.archived = false ORDER BY s.receivedDate ASC")
    List<LocalDate> findAllReceivedDates();
}
