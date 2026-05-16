package com.hospital.controller;

import com.hospital.dto.ApiResponse;
import com.hospital.dto.BillDto;
import com.hospital.enums.BillStatus;
import com.hospital.service.BillingService;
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
@RequestMapping("/api/bills")
@Tag(name = "Billing", description = "Generate and manage patient bills and payments")
@SecurityRequirement(name = "bearerAuth")
public class BillingController {

    @Autowired private BillingService billingService;

    @PostMapping
    @Operation(summary = "Generate a new bill for a patient")
    public ResponseEntity<ApiResponse<BillDto>> generate(@Valid @RequestBody BillDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Bill generated", billingService.generateBill(dto)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get bill by ID")
    public ResponseEntity<ApiResponse<BillDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(billingService.getById(id)));
    }

    @GetMapping("/number/{billNumber}")
    @Operation(summary = "Get bill by bill number (e.g. BILL-XXXXXXXX)")
    public ResponseEntity<ApiResponse<BillDto>> getByNumber(@PathVariable String billNumber) {
        return ResponseEntity.ok(ApiResponse.success(billingService.getByBillNumber(billNumber)));
    }

    @GetMapping("/patient/{patientId}")
    @Operation(summary = "Get all bills for a patient")
    public ResponseEntity<ApiResponse<Page<BillDto>>> getByPatient(
            @PathVariable Long patientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                billingService.getByPatient(patientId,
                        PageRequest.of(page, size, Sort.by("generatedAt").descending()))));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get bills by status (PENDING, PARTIALLY_PAID, PAID, CANCELLED)")
    public ResponseEntity<ApiResponse<Page<BillDto>>> getByStatus(
            @PathVariable BillStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                billingService.getByStatus(status,
                        PageRequest.of(page, size, Sort.by("generatedAt").descending()))));
    }

    @PostMapping("/{id}/pay")
    @Operation(summary = "Process a payment for a bill")
    public ResponseEntity<ApiResponse<BillDto>> pay(
            @PathVariable Long id,
            @Valid @RequestBody BillDto.PaymentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Payment processed",
                billingService.processPayment(id, request)));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel a bill")
    public ResponseEntity<ApiResponse<BillDto>> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Bill cancelled", billingService.cancelBill(id)));
    }

    @GetMapping("/stats/today-revenue")
    @Operation(summary = "Get today's total revenue")
    public ResponseEntity<ApiResponse<Double>> getTodayRevenue() {
        return ResponseEntity.ok(ApiResponse.success(billingService.getTodayRevenue()));
    }

    @GetMapping("/stats/outstanding")
    @Operation(summary = "Get total outstanding (unpaid) amount")
    public ResponseEntity<ApiResponse<Double>> getOutstanding() {
        return ResponseEntity.ok(ApiResponse.success(billingService.getOutstandingAmount()));
    }
}
