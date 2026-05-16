package com.hospital.controller;

import com.hospital.dto.ApiResponse;
import com.hospital.dto.MedicalRecordDto;
import com.hospital.service.MedicalRecordService;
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
@RequestMapping("/api/medical-records")
@Tag(name = "Medical Records", description = "Patient medical history and prescriptions")
@SecurityRequirement(name = "bearerAuth")
public class MedicalRecordController {

    @Autowired private MedicalRecordService medicalRecordService;

    @PostMapping
    @Operation(summary = "Create a medical record for a patient visit")
    public ResponseEntity<ApiResponse<MedicalRecordDto>> create(
            @Valid @RequestBody MedicalRecordDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Record created", medicalRecordService.create(dto)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get medical record by ID")
    public ResponseEntity<ApiResponse<MedicalRecordDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(medicalRecordService.getById(id)));
    }

    @GetMapping("/patient/{patientId}")
    @Operation(summary = "Get all medical records for a patient")
    public ResponseEntity<ApiResponse<Page<MedicalRecordDto>>> getByPatient(
            @PathVariable Long patientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                medicalRecordService.getByPatient(patientId,
                        PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/doctor/{doctorId}")
    @Operation(summary = "Get all records created by a doctor")
    public ResponseEntity<ApiResponse<Page<MedicalRecordDto>>> getByDoctor(
            @PathVariable Long doctorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                medicalRecordService.getByDoctor(doctorId,
                        PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a medical record")
    public ResponseEntity<ApiResponse<MedicalRecordDto>> update(
            @PathVariable Long id, @RequestBody MedicalRecordDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Record updated", medicalRecordService.update(id, dto)));
    }
}
