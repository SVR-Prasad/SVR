package com.hospital.controller;

import com.hospital.dto.ApiResponse;
import com.hospital.dto.DashboardDto;
import com.hospital.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "Hospital-wide statistics and overview")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {

    @Autowired private DashboardService dashboardService;

    @GetMapping
    @Operation(summary = "Get hospital dashboard statistics")
    public ResponseEntity<ApiResponse<DashboardDto>> getStats() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getStats()));
    }
}
