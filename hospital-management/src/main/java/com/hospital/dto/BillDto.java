package com.hospital.dto;

import com.hospital.enums.BillStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class BillDto {
    private Long id;
    private String billNumber;

    @NotNull private Long patientId;
    private Long admissionId;
    private Long appointmentId;

    private Double consultationCharge = 0.0;
    private Double bedCharge = 0.0;
    private Double medicineCharge = 0.0;
    private Double labCharge = 0.0;
    private Double otherCharge = 0.0;
    private Double discountPercent = 0.0;
    private Double taxPercent = 18.0;
    private Double totalAmount;
    private Double paidAmount = 0.0;
    private Double dueAmount;
    private BillStatus status;
    private String paymentMethod;
    private String notes;
    private LocalDateTime generatedAt;
    private LocalDateTime paidAt;

    private List<BillItemDto> billItems;

    // Populated in responses
    private String patientName;

    @Data
    public static class BillItemDto {
        private Long id;
        private String description;
        private Integer quantity;
        private Double unitPrice;
        private Double totalPrice;
    }

    @Data
    public static class PaymentRequest {
        @NotNull private Double amount;
        private String paymentMethod;
    }
}
