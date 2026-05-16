package com.hospital.controller;

import com.hospital.dto.AdmissionDto;
import com.hospital.dto.ApiResponse;
import com.hospital.service.AdmissionService;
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

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admissions")
@Tag(name = "Admissions", description = "Patient admission and discharge")
@SecurityRequirement(name = "bearerAuth")
public class AdmissionController {

    @Autowired private AdmissionService admissionService;

    @PostMapping
    @Operation(summary = "Admit a patient to a bed")
    public ResponseEntity<ApiResponse<AdmissionDto>> admit(@Valid @RequestBody AdmissionDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Patient admitted", admissionService.admit(dto)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get admission by ID")
    public ResponseEntity<ApiResponse<AdmissionDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(admissionService.getById(id)));
    }

    @GetMapping("/current")
    @Operation(summary = "Get all currently admitted patients")
    public ResponseEntity<ApiResponse<List<AdmissionDto>>> getCurrent() {
        return ResponseEntity.ok(ApiResponse.success(admissionService.getCurrentAdmissions()));
    }

    @GetMapping("/patient/{patientId}")
    @Operation(summary = "Get admission history for a patient")
    public ResponseEntity<ApiResponse<Page<AdmissionDto>>> getByPatient(
            @PathVariable Long patientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                admissionService.getByPatient(patientId,
                        PageRequest.of(page, size, Sort.by("admissionDate").descending()))));
    }

    @PostMapping("/{id}/discharge")
    @Operation(summary = "Discharge a patient and release their bed")
    public ResponseEntity<ApiResponse<AdmissionDto>> discharge(
            @PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.success("Patient discharged",
                admissionService.discharge(id, body.get("dischargeSummary"), body.get("diagnosis"))));
    }
}
