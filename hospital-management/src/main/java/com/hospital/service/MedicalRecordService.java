package com.hospital.service;

import com.hospital.dto.MedicalRecordDto;
import com.hospital.entity.Doctor;
import com.hospital.entity.MedicalRecord;
import com.hospital.entity.Patient;
import com.hospital.entity.Prescription;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.MedicalRecordRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class MedicalRecordService {

    @Autowired private MedicalRecordRepository medicalRecordRepository;
    @Autowired private PatientService patientService;
    @Autowired private DoctorService doctorService;
    @Autowired private ModelMapper modelMapper;

    public MedicalRecordDto create(MedicalRecordDto dto) {
        Patient patient = patientService.findById(dto.getPatientId());
        Doctor doctor = doctorService.findById(dto.getDoctorId());

        MedicalRecord record = MedicalRecord.builder()
                .recordNumber("REC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .patient(patient)
                .doctor(doctor)
                .symptoms(dto.getSymptoms())
                .diagnosis(dto.getDiagnosis())
                .treatment(dto.getTreatment())
                .prescription(dto.getPrescription())
                .vitalSigns(dto.getVitalSigns())
                .labResults(dto.getLabResults())
                .followUpDate(dto.getFollowUpDate())
                .notes(dto.getNotes())
                .prescriptions(new ArrayList<>())
                .build();

        // Add prescriptions
        if (dto.getPrescriptions() != null) {
            for (MedicalRecordDto.PrescriptionDto p : dto.getPrescriptions()) {
                Prescription prescription = Prescription.builder()
                        .medicalRecord(record)
                        .medicineName(p.getMedicineName())
                        .dosage(p.getDosage())
                        .frequency(p.getFrequency())
                        .duration(p.getDuration())
                        .instructions(p.getInstructions())
                        .build();
                record.getPrescriptions().add(prescription);
            }
        }

        return toDto(medicalRecordRepository.save(record));
    }

    public MedicalRecordDto getById(Long id) {
        return toDto(findById(id));
    }

    public Page<MedicalRecordDto> getByPatient(Long patientId, Pageable pageable) {
        return medicalRecordRepository.findByPatientId(patientId, pageable).map(this::toDto);
    }

    public Page<MedicalRecordDto> getByDoctor(Long doctorId, Pageable pageable) {
        return medicalRecordRepository.findByDoctorId(doctorId, pageable).map(this::toDto);
    }

    public MedicalRecordDto update(Long id, MedicalRecordDto dto) {
        MedicalRecord record = findById(id);
        record.setSymptoms(dto.getSymptoms());
        record.setDiagnosis(dto.getDiagnosis());
        record.setTreatment(dto.getTreatment());
        record.setPrescription(dto.getPrescription());
        record.setVitalSigns(dto.getVitalSigns());
        record.setLabResults(dto.getLabResults());
        record.setFollowUpDate(dto.getFollowUpDate());
        record.setNotes(dto.getNotes());
        return toDto(medicalRecordRepository.save(record));
    }

    public MedicalRecord findById(Long id) {
        return medicalRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medical record not found: " + id));
    }

    private MedicalRecordDto toDto(MedicalRecord r) {
        MedicalRecordDto dto = modelMapper.map(r, MedicalRecordDto.class);
        dto.setPatientName(r.getPatient().getFullName());
        dto.setDoctorName(r.getDoctor().getFullName());

        if (r.getPrescriptions() != null) {
            List<MedicalRecordDto.PrescriptionDto> prescDtos = r.getPrescriptions().stream()
                    .map(p -> {
                        MedicalRecordDto.PrescriptionDto pd = new MedicalRecordDto.PrescriptionDto();
                        pd.setId(p.getId());
                        pd.setMedicineName(p.getMedicineName());
                        pd.setDosage(p.getDosage());
                        pd.setFrequency(p.getFrequency());
                        pd.setDuration(p.getDuration());
                        pd.setInstructions(p.getInstructions());
                        return pd;
                    }).toList();
            dto.setPrescriptions(prescDtos);
        }
        return dto;
    }
}
