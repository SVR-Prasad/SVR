package com.hospital.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class MedicalRecordDto {
    private Long id;
    private String recordNumber;

    @NotNull private Long patientId;
    @NotNull private Long doctorId;
    private Long appointmentId;

    private String symptoms;
    private String diagnosis;
    private String treatment;
    private String prescription;
    private String vitalSigns;
    private String labResults;
    private LocalDate followUpDate;
    private String notes;
    private LocalDateTime createdAt;

    private List<PrescriptionDto> prescriptions;

    // Populated in responses
    private String patientName;
    private String doctorName;

    @Data
    public static class PrescriptionDto {
        private Long id;
        private String medicineName;
        private String dosage;
        private String frequency;
        private String duration;
        private String instructions;
    }
}
