package com.hospital.service;

import com.hospital.dto.AdmissionDto;
import com.hospital.entity.Admission;
import com.hospital.entity.Bed;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.exception.BadRequestException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.AdmissionRepository;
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
public class AdmissionService {

    @Autowired private AdmissionRepository admissionRepository;
    @Autowired private PatientService patientService;
    @Autowired private DoctorService doctorService;
    @Autowired private WardBedService wardBedService;
    @Autowired private ModelMapper modelMapper;

    public AdmissionDto admit(AdmissionDto dto) {
        Patient patient = patientService.findById(dto.getPatientId());
        Doctor doctor = doctorService.findById(dto.getDoctorId());
        Bed bed = wardBedService.getBedById(dto.getBedId());

        // Check patient not already admitted
        admissionRepository.findByPatientIdAndDischargedFalse(patient.getId()).ifPresent(a -> {
            throw new BadRequestException("Patient is already admitted (Admission: " + a.getAdmissionNumber() + ")");
        });

        wardBedService.occupyBed(bed.getId());

        Admission admission = Admission.builder()
                .admissionNumber("ADM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .patient(patient)
                .doctor(doctor)
                .bed(bed)
                .admissionDate(dto.getAdmissionDate() != null ? dto.getAdmissionDate() : LocalDate.now())
                .admissionReason(dto.getAdmissionReason())
                .diagnosis(dto.getDiagnosis())
                .discharged(false)
                .build();

        return toDto(admissionRepository.save(admission));
    }

    public AdmissionDto discharge(Long id, String dischargeSummary, String diagnosis) {
        Admission admission = findById(id);
        if (admission.isDischarged()) {
            throw new BadRequestException("Patient is already discharged");
        }

        admission.setDischarged(true);
        admission.setDischargeDate(LocalDate.now());
        admission.setDischargeSummary(dischargeSummary);
        if (diagnosis != null) admission.setDiagnosis(diagnosis);

        wardBedService.releaseBed(admission.getBed().getId());
        return toDto(admissionRepository.save(admission));
    }

    public AdmissionDto getById(Long id) {
        return toDto(findById(id));
    }

    public List<AdmissionDto> getCurrentAdmissions() {
        return admissionRepository.findByDischargedFalse().stream().map(this::toDto).toList();
    }

    public Page<AdmissionDto> getByPatient(Long patientId, Pageable pageable) {
        return admissionRepository.findByPatientId(patientId, pageable).map(this::toDto);
    }

    public Admission findById(Long id) {
        return admissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admission not found: " + id));
    }

    private AdmissionDto toDto(Admission a) {
        AdmissionDto dto = modelMapper.map(a, AdmissionDto.class);
        dto.setPatientName(a.getPatient().getFullName());
        dto.setDoctorName(a.getDoctor().getFullName());
        dto.setBedNumber(a.getBed().getBedNumber());
        dto.setWardName(a.getBed().getWard().getName());
        dto.setDaysAdmitted(a.getDaysAdmitted());
        return dto;
    }
}
