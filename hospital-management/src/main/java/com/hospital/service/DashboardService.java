package com.hospital.service;

import com.hospital.dto.DashboardDto;
import com.hospital.enums.AppointmentStatus;
import com.hospital.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class DashboardService {

    @Autowired private PatientRepository patientRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private AdmissionRepository admissionRepository;
    @Autowired private BedRepository bedRepository;
    @Autowired private BillingService billingService;

    public DashboardDto getStats() {
        return DashboardDto.builder()
                .totalPatients(patientRepository.countActivePatients())
                .totalDoctors(doctorRepository.findByActiveTrue(
                        org.springframework.data.domain.PageRequest.of(0, 1)).getTotalElements())
                .todayAppointments(appointmentRepository.countByDate(LocalDate.now()))
                .currentAdmissions(admissionRepository.countCurrentAdmissions())
                .availableBeds(bedRepository.countAvailableBeds())
                .occupiedBeds(bedRepository.countOccupiedBeds())
                .todayRevenue(billingService.getTodayRevenue())
                .outstandingAmount(billingService.getOutstandingAmount())
                .pendingAppointments(appointmentRepository.countByStatus(AppointmentStatus.SCHEDULED))
                .completedAppointmentsToday(appointmentRepository
                        .findByAppointmentDateAndStatus(LocalDate.now(), AppointmentStatus.COMPLETED).size())
                .build();
    }
}
