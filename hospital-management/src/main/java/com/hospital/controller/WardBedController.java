package com.hospital.controller;

import com.hospital.dto.ApiResponse;
import com.hospital.entity.Bed;
import com.hospital.entity.Ward;
import com.hospital.enums.BedStatus;
import com.hospital.service.WardBedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wards")
@Tag(name = "Wards & Beds", description = "Ward and bed management")
@SecurityRequirement(name = "bearerAuth")
public class WardBedController {

    @Autowired private WardBedService wardBedService;

    // ─── Wards ────────────────────────────────────────────────────────────────

    @PostMapping
    @Operation(summary = "Create a new ward")
    public ResponseEntity<ApiResponse<Ward>> createWard(@RequestBody Map<String, Object> body) {
        Ward ward = wardBedService.createWard(
                body.get("wardNumber").toString(),
                body.get("name").toString(),
                body.get("type").toString(),
                Integer.parseInt(body.get("totalBeds").toString()),
                Long.parseLong(body.get("departmentId").toString())
        );
        return ResponseEntity.ok(ApiResponse.success("Ward created", ward));
    }

    @GetMapping
    @Operation(summary = "Get all active wards")
    public ResponseEntity<ApiResponse<List<Ward>>> getAllWards() {
        return ResponseEntity.ok(ApiResponse.success(wardBedService.getAllWards()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get ward by ID")
    public ResponseEntity<ApiResponse<Ward>> getWardById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(wardBedService.getWardById(id)));
    }

    @GetMapping("/department/{deptId}")
    @Operation(summary = "Get wards by department")
    public ResponseEntity<ApiResponse<List<Ward>>> getByDepartment(@PathVariable Long deptId) {
        return ResponseEntity.ok(ApiResponse.success(wardBedService.getWardsByDepartment(deptId)));
    }

    // ─── Beds ─────────────────────────────────────────────────────────────────

    @PostMapping("/{wardId}/beds")
    @Operation(summary = "Add a bed to a ward")
    public ResponseEntity<ApiResponse<Bed>> createBed(
            @PathVariable Long wardId, @RequestBody Map<String, Object> body) {
        Bed bed = wardBedService.createBed(
                body.get("bedNumber").toString(),
                body.get("bedType").toString(),
                Double.parseDouble(body.get("chargePerDay").toString()),
                wardId
        );
        return ResponseEntity.ok(ApiResponse.success("Bed created", bed));
    }

    @GetMapping("/{wardId}/beds")
    @Operation(summary = "Get all beds in a ward")
    public ResponseEntity<ApiResponse<List<Bed>>> getBedsByWard(@PathVariable Long wardId) {
        return ResponseEntity.ok(ApiResponse.success(wardBedService.getBedsByWard(wardId)));
    }

    @GetMapping("/{wardId}/beds/available")
    @Operation(summary = "Get available beds in a ward")
    public ResponseEntity<ApiResponse<List<Bed>>> getAvailableBedsInWard(@PathVariable Long wardId) {
        return ResponseEntity.ok(ApiResponse.success(wardBedService.getAvailableBedsByWard(wardId)));
    }

    @GetMapping("/beds/available")
    @Operation(summary = "Get all available beds across hospital")
    public ResponseEntity<ApiResponse<List<Bed>>> getAllAvailableBeds() {
        return ResponseEntity.ok(ApiResponse.success(wardBedService.getAvailableBeds()));
    }

    @PatchMapping("/beds/{bedId}/status")
    @Operation(summary = "Update bed status (AVAILABLE, MAINTENANCE, RESERVED)")
    public ResponseEntity<ApiResponse<Bed>> updateBedStatus(
            @PathVariable Long bedId, @RequestParam BedStatus status) {
        return ResponseEntity.ok(ApiResponse.success(wardBedService.updateBedStatus(bedId, status)));
    }
}
