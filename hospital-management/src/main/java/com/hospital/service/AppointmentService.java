package com.hospital.service;

import com.hospital.dto.AppointmentDto;
import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.enums.AppointmentStatus;
import com.hospital.exception.BadRequestException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.AppointmentRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AppointmentService {

    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private PatientService patientService;
    @Autowired private DoctorService doctorService;
    @Autowired private ModelMapper modelMapper;

    public AppointmentDto book(AppointmentDto dto) {
        Patient patient = patientService.findById(dto.getPatientId());
        Doctor doctor = doctorService.findById(dto.getDoctorId());

        // Check for time conflict
        List<Appointment> existing = appointmentRepository
                .findByDoctorIdAndAppointmentDate(doctor.getId(), dto.getAppointmentDate());
        boolean conflict = existing.stream()
                .anyMatch(a -> a.getAppointmentTime().equals(dto.getAppointmentTime())
                        && a.getStatus() != AppointmentStatus.CANCELLED);
        if (conflict) {
            throw new BadRequestException("Doctor already has an appointment at this time");
        }

        Appointment appointment = Appointment.builder()
                .appointmentNumber("APT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .patient(patient)
                .doctor(doctor)
                .appointmentDate(dto.getAppointmentDate())
                .appointmentTime(dto.getAppointmentTime())
                .status(AppointmentStatus.SCHEDULED)
                .reason(dto.getReason())
                .notes(dto.getNotes())
                .build();

        return toDto(appointmentRepository.save(appointment));
    }

    public AppointmentDto getById(Long id) {
        return toDto(findById(id));
    }

    public Page<AppointmentDto> getByPatient(Long patientId, Pageable pageable) {
        return appointmentRepository.findByPatientId(patientId, pageable).map(this::toDto);
    }

    public Page<AppointmentDto> getByDoctor(Long doctorId, Pageable pageable) {
        return appointmentRepository.findByDoctorId(doctorId, pageable).map(this::toDto);
    }

    public List<AppointmentDto> getTodayAppointments() {
        return appointmentRepository
                .findByAppointmentDateAndStatus(LocalDate.now(), AppointmentStatus.SCHEDULED)
                .stream().map(this::toDto).toList();
    }

    public AppointmentDto updateStatus(Long id, AppointmentStatus status) {
        Appointment appointment = findById(id);
        appointment.setStatus(status);
        return toDto(appointmentRepository.save(appointment));
    }

    public AppointmentDto update(Long id, AppointmentDto dto) {
        Appointment appointment = findById(id);
        if (appointment.getStatus() == AppointmentStatus.COMPLETED
                || appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new BadRequestException("Cannot update a completed or cancelled appointment");
        }
        appointment.setAppointmentDate(dto.getAppointmentDate());
        appointment.setAppointmentTime(dto.getAppointmentTime());
        appointment.setReason(dto.getReason());
        appointment.setNotes(dto.getNotes());
        return toDto(appointmentRepository.save(appointment));
    }

    public void cancel(Long id) {
        Appointment appointment = findById(id);
        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new BadRequestException("Cannot cancel a completed appointment");
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
    }

    public Appointment findById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + id));
    }

    private AppointmentDto toDto(Appointment a) {
        AppointmentDto dto = modelMapper.map(a, AppointmentDto.class);
        dto.setPatientId(a.getPatient().getId());
        dto.setPatientName(a.getPatient().getFullName());
        dto.setDoctorId(a.getDoctor().getId());
        dto.setDoctorName(a.getDoctor().getFullName());
        dto.setSpecialization(a.getDoctor().getSpecialization());
        return dto;
    }
}
