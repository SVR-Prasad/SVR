package com.hospital.service;

import com.hospital.dto.PatientDto;
import com.hospital.entity.Patient;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.PatientRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.UUID;

@Service
@Transactional
public class PatientService {

    @Autowired private PatientRepository patientRepository;
    @Autowired private ModelMapper modelMapper;

    public PatientDto register(PatientDto dto) {
        Patient patient = modelMapper.map(dto, Patient.class);
        patient.setPatientId("PAT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        Patient saved = patientRepository.save(patient);
        return toDto(saved);
    }

    public PatientDto getById(Long id) {
        return toDto(findById(id));
    }

    public PatientDto getByPatientId(String patientId) {
        return toDto(patientRepository.findByPatientId(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + patientId)));
    }

    public Page<PatientDto> getAll(Pageable pageable) {
        return patientRepository.findByActiveTrue(pageable).map(this::toDto);
    }

    public Page<PatientDto> search(String query, Pageable pageable) {
        return patientRepository.searchPatients(query, pageable).map(this::toDto);
    }

    public PatientDto update(Long id, PatientDto dto) {
        Patient existing = findById(id);
        modelMapper.map(dto, existing);
        existing.setId(id);
        return toDto(patientRepository.save(existing));
    }

    public void deactivate(Long id) {
        Patient patient = findById(id);
        patient.setActive(false);
        patientRepository.save(patient);
    }

    public Patient findById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));
    }

    private PatientDto toDto(Patient patient) {
        PatientDto dto = modelMapper.map(patient, PatientDto.class);
        dto.setFullName(patient.getFullName());
        if (patient.getDateOfBirth() != null) {
            dto.setAge(Period.between(patient.getDateOfBirth(), LocalDate.now()).getYears());
        }
        return dto;
    }
}
