package com.hospital.controller;

import com.hospital.dto.ApiResponse;
import com.hospital.dto.AppointmentDto;
import com.hospital.enums.AppointmentStatus;
import com.hospital.service.AppointmentService;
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

@RestController
@RequestMapping("/api/appointments")
@Tag(name = "Appointments", description = "Book and manage patient appointments")
@SecurityRequirement(name = "bearerAuth")
public class AppointmentController {

    @Autowired private AppointmentService appointmentService;

    @PostMapping
    @Operation(summary = "Book a new appointment")
    public ResponseEntity<ApiResponse<AppointmentDto>> book(@Valid @RequestBody AppointmentDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Appointment booked", appointmentService.book(dto)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get appointment by ID")
    public ResponseEntity<ApiResponse<AppointmentDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(appointmentService.getById(id)));
    }

    @GetMapping("/today")
    @Operation(summary = "Get today's scheduled appointments")
    public ResponseEntity<ApiResponse<List<AppointmentDto>>> getToday() {
        return ResponseEntity.ok(ApiResponse.success(appointmentService.getTodayAppointments()));
    }

    @GetMapping("/patient/{patientId}")
    @Operation(summary = "Get all appointments for a patient")
    public ResponseEntity<ApiResponse<Page<AppointmentDto>>> getByPatient(
            @PathVariable Long patientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                appointmentService.getByPatient(patientId,
                        PageRequest.of(page, size, Sort.by("appointmentDate").descending()))));
    }

    @GetMapping("/doctor/{doctorId}")
    @Operation(summary = "Get all appointments for a doctor")
    public ResponseEntity<ApiResponse<Page<AppointmentDto>>> getByDoctor(
            @PathVariable Long doctorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                appointmentService.getByDoctor(doctorId,
                        PageRequest.of(page, size, Sort.by("appointmentDate").descending()))));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update appointment details")
    public ResponseEntity<ApiResponse<AppointmentDto>> update(
            @PathVariable Long id, @RequestBody AppointmentDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Appointment updated", appointmentService.update(id, dto)));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update appointment status (CONFIRMED, COMPLETED, NO_SHOW, etc.)")
    public ResponseEntity<ApiResponse<AppointmentDto>> updateStatus(
            @PathVariable Long id, @RequestParam AppointmentStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Status updated",
                appointmentService.updateStatus(id, status)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel an appointment")
    public ResponseEntity<ApiResponse<?>> cancel(@PathVariable Long id) {
        appointmentService.cancel(id);
        return ResponseEntity.ok(ApiResponse.success("Appointment cancelled", null));
    }
}
