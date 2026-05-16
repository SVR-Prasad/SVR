package com.hospital.dto;

import com.hospital.enums.AppointmentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class AppointmentDto {
    private Long id;
    private String appointmentNumber;

    @NotNull private Long patientId;
    @NotNull private Long doctorId;
    @NotNull private LocalDate appointmentDate;
    @NotNull private LocalTime appointmentTime;

    private AppointmentStatus status;
    private String reason;
    private String notes;
    private LocalDateTime createdAt;

    // Populated in responses
    private String patientName;
    private String doctorName;
    private String specialization;
}
