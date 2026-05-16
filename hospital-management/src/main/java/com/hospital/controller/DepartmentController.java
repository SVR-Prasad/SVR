package com.hospital.controller;

import com.hospital.dto.ApiResponse;
import com.hospital.entity.Department;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.DepartmentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/departments")
@Tag(name = "Departments", description = "Hospital department management")
@SecurityRequirement(name = "bearerAuth")
public class DepartmentController {

    @Autowired private DepartmentRepository departmentRepository;

    @PostMapping
    @Operation(summary = "Create a new department")
    public ResponseEntity<ApiResponse<Department>> create(@RequestBody Map<String, Object> body) {
        Department dept = Department.builder()
                .name(body.get("name").toString())
                .description(body.getOrDefault("description", "").toString())
                .headDoctor(body.getOrDefault("headDoctor", "").toString())
                .floorNumber(body.get("floorNumber") != null
                        ? Integer.parseInt(body.get("floorNumber").toString()) : null)
                .active(true)
                .build();
        return ResponseEntity.ok(ApiResponse.success("Department created",
                departmentRepository.save(dept)));
    }

    @GetMapping
    @Operation(summary = "Get all active departments")
    public ResponseEntity<ApiResponse<List<Department>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(departmentRepository.findByActiveTrue()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get department by ID")
    public ResponseEntity<ApiResponse<Department>> getById(@PathVariable Long id) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + id));
        return ResponseEntity.ok(ApiResponse.success(dept));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a department")
    public ResponseEntity<ApiResponse<Department>> update(
            @PathVariable Long id, @RequestBody Map<String, Object> body) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + id));
        if (body.containsKey("name")) dept.setName(body.get("name").toString());
        if (body.containsKey("description")) dept.setDescription(body.get("description").toString());
        if (body.containsKey("headDoctor")) dept.setHeadDoctor(body.get("headDoctor").toString());
        return ResponseEntity.ok(ApiResponse.success("Department updated",
                departmentRepository.save(dept)));
    }
}
