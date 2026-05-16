package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class AdmissionDto {
    private Long id;
    private String admissionNumber;

    @NotNull private Long patientId;
    @NotNull private Long doctorId;
    @NotNull private Long bedId;
    @NotNull private LocalDate admissionDate;

    @NotBlank private String admissionReason;

    private String diagnosis;
    private String dischargeSummary;
    private LocalDate dischargeDate;
    private boolean discharged;
    private long daysAdmitted;

    // Populated in responses
    private String patientName;
    private String doctorName;
    private String bedNumber;
    private String wardName;
}
