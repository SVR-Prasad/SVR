package com.hospital.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardDto {
    private long totalPatients;
    private long totalDoctors;
    private long todayAppointments;
    private long currentAdmissions;
    private long availableBeds;
    private long occupiedBeds;
    private double todayRevenue;
    private double outstandingAmount;
    private long pendingAppointments;
    private long completedAppointmentsToday;
}
