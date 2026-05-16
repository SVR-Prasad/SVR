package com.hospital.repository;

import com.hospital.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByDoctorId(Long doctorId);
    List<Schedule> findByDoctorIdAndScheduleDate(Long doctorId, LocalDate date);

    @Query("SELECT s FROM Schedule s WHERE s.doctor.id = :doctorId " +
           "AND s.scheduleDate >= :fromDate AND s.available = true")
    List<Schedule> findAvailableSchedules(@Param("doctorId") Long doctorId,
                                          @Param("fromDate") LocalDate fromDate);
}
