package com.hospital.repository;

import com.hospital.entity.Admission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AdmissionRepository extends JpaRepository<Admission, Long> {
    Optional<Admission> findByAdmissionNumber(String admissionNumber);
    Optional<Admission> findByPatientIdAndDischargedFalse(Long patientId);
    List<Admission> findByDischargedFalse();
    Page<Admission> findByPatientId(Long patientId, Pageable pageable);

    @Query("SELECT COUNT(a) FROM Admission a WHERE a.discharged = false")
    long countCurrentAdmissions();
}
