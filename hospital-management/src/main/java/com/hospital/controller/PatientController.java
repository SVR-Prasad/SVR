package com.hospital.controller;

import com.hospital.dto.ApiResponse;
import com.hospital.dto.PatientDto;
import com.hospital.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patients")
@Tag(name = "Patients", description = "Patient registration and management")
@SecurityRequirement(name = "bearerAuth")
public class PatientController {

    @Autowired private PatientService patientService;

    @PostMapping
    @Operation(summary = "Register a new patient")
    public ResponseEntity<ApiResponse<PatientDto>> register(@Valid @RequestBody PatientDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Patient registered", patientService.register(dto)));
    }

    @GetMapping
    @Operation(summary = "Get all active patients (paginated)")
    public ResponseEntity<ApiResponse<Page<PatientDto>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<PatientDto> patients = patientService.getAll(
                PageRequest.of(page, size, Sort.by("registeredAt").descending()));
        return ResponseEntity.ok(ApiResponse.success(patients));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get patient by ID")
    public ResponseEntity<ApiResponse<PatientDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getById(id)));
    }

    @GetMapping("/pid/{patientId}")
    @Operation(summary = "Get patient by patient ID (e.g. PAT-XXXXXXXX)")
    public ResponseEntity<ApiResponse<PatientDto>> getByPatientId(@PathVariable String patientId) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getByPatientId(patientId)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search patients by name, phone, or patient ID")
    public ResponseEntity<ApiResponse<Page<PatientDto>>> search(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                patientService.search(query, PageRequest.of(page, size))));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update patient details")
    public ResponseEntity<ApiResponse<PatientDto>> update(
            @PathVariable Long id, @Valid @RequestBody PatientDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Patient updated", patientService.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deactivate a patient record")
    public ResponseEntity<ApiResponse<?>> deactivate(@PathVariable Long id) {
        patientService.deactivate(id);
        return ResponseEntity.ok(ApiResponse.success("Patient deactivated", null));
    }
}
