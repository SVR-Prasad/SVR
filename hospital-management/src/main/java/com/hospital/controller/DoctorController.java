package com.hospital.controller;

import com.hospital.dto.ApiResponse;
import com.hospital.dto.DoctorDto;
import com.hospital.entity.Schedule;
import com.hospital.service.DoctorService;
import com.hospital.service.ScheduleService;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctors")
@Tag(name = "Doctors", description = "Doctor management and scheduling")
@SecurityRequirement(name = "bearerAuth")
public class DoctorController {

    @Autowired private DoctorService doctorService;
    @Autowired private ScheduleService scheduleService;

    @PostMapping
    @Operation(summary = "Add a new doctor")
    public ResponseEntity<ApiResponse<DoctorDto>> create(@Valid @RequestBody DoctorDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Doctor added", doctorService.create(dto)));
    }

    @GetMapping
    @Operation(summary = "Get all active doctors (paginated)")
    public ResponseEntity<ApiResponse<Page<DoctorDto>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                doctorService.getAll(PageRequest.of(page, size, Sort.by("firstName")))));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get doctor by ID")
    public ResponseEntity<ApiResponse<DoctorDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getById(id)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search doctors by name or specialization")
    public ResponseEntity<ApiResponse<Page<DoctorDto>>> search(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                doctorService.search(query, PageRequest.of(page, size))));
    }

    @GetMapping("/specializations")
    @Operation(summary = "Get all available specializations")
    public ResponseEntity<ApiResponse<List<String>>> getSpecializations() {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getAllSpecializations()));
    }

    @GetMapping("/specialization/{spec}")
    @Operation(summary = "Get doctors by specialization")
    public ResponseEntity<ApiResponse<List<DoctorDto>>> getBySpecialization(@PathVariable String spec) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getBySpecialization(spec)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update doctor details")
    public ResponseEntity<ApiResponse<DoctorDto>> update(
            @PathVariable Long id, @Valid @RequestBody DoctorDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Doctor updated", doctorService.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deactivate a doctor")
    public ResponseEntity<ApiResponse<?>> deactivate(@PathVariable Long id) {
        doctorService.deactivate(id);
        return ResponseEntity.ok(ApiResponse.success("Doctor deactivated", null));
    }

    // ─── Scheduling ───────────────────────────────────────────────────────────

    @PostMapping("/{id}/schedules")
    @Operation(summary = "Create a schedule for a doctor")
    public ResponseEntity<ApiResponse<Schedule>> createSchedule(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        Schedule s = scheduleService.createSchedule(
                id,
                LocalDate.parse(body.get("date").toString()),
                body.get("startTime").toString(),
                body.get("endTime").toString(),
                Integer.parseInt(body.get("maxPatients").toString()),
                body.getOrDefault("notes", "").toString()
        );
        return ResponseEntity.ok(ApiResponse.success("Schedule created", s));
    }

    @GetMapping("/{id}/schedules")
    @Operation(summary = "Get all schedules for a doctor")
    public ResponseEntity<ApiResponse<List<Schedule>>> getSchedules(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(scheduleService.getDoctorSchedules(id)));
    }

    @GetMapping("/{id}/schedules/available")
    @Operation(summary = "Get available (upcoming) schedules for a doctor")
    public ResponseEntity<ApiResponse<List<Schedule>>> getAvailableSchedules(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(scheduleService.getAvailableSchedules(id)));
    }

    @PatchMapping("/schedules/{scheduleId}/toggle")
    @Operation(summary = "Toggle schedule availability")
    public ResponseEntity<ApiResponse<?>> toggleSchedule(@PathVariable Long scheduleId) {
        scheduleService.toggleAvailability(scheduleId);
        return ResponseEntity.ok(ApiResponse.success("Schedule availability toggled", null));
    }

    @DeleteMapping("/schedules/{scheduleId}")
    @Operation(summary = "Delete a schedule")
    public ResponseEntity<ApiResponse<?>> deleteSchedule(@PathVariable Long scheduleId) {
        scheduleService.deleteSchedule(scheduleId);
        return ResponseEntity.ok(ApiResponse.success("Schedule deleted", null));
    }
}
