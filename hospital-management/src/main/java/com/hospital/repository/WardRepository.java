package com.hospital.repository;

import com.hospital.entity.Ward;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WardRepository extends JpaRepository<Ward, Long> {
    List<Ward> findByDepartmentId(Long departmentId);
    List<Ward> findByActiveTrue();
}
