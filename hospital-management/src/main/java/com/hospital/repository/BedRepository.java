package com.hospital.repository;

import com.hospital.entity.Bed;
import com.hospital.enums.BedStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BedRepository extends JpaRepository<Bed, Long> {
    List<Bed> findByWardId(Long wardId);
    List<Bed> findByStatus(BedStatus status);
    List<Bed> findByWardIdAndStatus(Long wardId, BedStatus status);

    @Query("SELECT COUNT(b) FROM Bed b WHERE b.status = 'AVAILABLE'")
    long countAvailableBeds();

    @Query("SELECT COUNT(b) FROM Bed b WHERE b.status = 'OCCUPIED'")
    long countOccupiedBeds();
}
