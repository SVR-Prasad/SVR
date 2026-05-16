package com.hospital.repository;

import com.hospital.entity.Bill;
import com.hospital.enums.BillStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {
    Optional<Bill> findByBillNumber(String billNumber);
    Page<Bill> findByPatientId(Long patientId, Pageable pageable);
    Page<Bill> findByStatus(BillStatus status, Pageable pageable);

    @Query("SELECT COALESCE(SUM(b.paidAmount), 0) FROM Bill b " +
           "WHERE b.paidAt BETWEEN :from AND :to")
    Double sumRevenueByDateRange(@Param("from") LocalDateTime from,
                                 @Param("to") LocalDateTime to);

    @Query("SELECT COALESCE(SUM(b.totalAmount - b.paidAmount), 0) FROM Bill b " +
           "WHERE b.status IN ('PENDING', 'PARTIALLY_PAID')")
    Double sumOutstandingAmount();
}
