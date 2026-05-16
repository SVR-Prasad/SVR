package com.hospital.service;

import com.hospital.dto.DoctorDto;
import com.hospital.entity.Department;
import com.hospital.entity.Doctor;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.DoctorRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class DoctorService {

    @Autowired private DoctorRepository doctorRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private ModelMapper modelMapper;

    public DoctorDto create(DoctorDto dto) {
        Doctor doctor = modelMapper.map(dto, Doctor.class);
        doctor.setDoctorId("DOC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        if (dto.getDepartmentId() != null) {
            Department dept = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
            doctor.setDepartment(dept);
        }
        return toDto(doctorRepository.save(doctor));
    }

    public DoctorDto getById(Long id) {
        return toDto(findById(id));
    }

    public Page<DoctorDto> getAll(Pageable pageable) {
        return doctorRepository.findByActiveTrue(pageable).map(this::toDto);
    }

    public Page<DoctorDto> search(String query, Pageable pageable) {
        return doctorRepository.searchDoctors(query, pageable).map(this::toDto);
    }

    public List<DoctorDto> getBySpecialization(String specialization) {
        return doctorRepository.findBySpecialization(specialization)
                .stream().map(this::toDto).toList();
    }

    public List<String> getAllSpecializations() {
        return doctorRepository.findAllSpecializations();
    }

    public DoctorDto update(Long id, DoctorDto dto) {
        Doctor existing = findById(id);
        modelMapper.map(dto, existing);
        existing.setId(id);
        if (dto.getDepartmentId() != null) {
            Department dept = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
            existing.setDepartment(dept);
        }
        return toDto(doctorRepository.save(existing));
    }

    public void deactivate(Long id) {
        Doctor doctor = findById(id);
        doctor.setActive(false);
        doctorRepository.save(doctor);
    }

    public Doctor findById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));
    }

    private DoctorDto toDto(Doctor doctor) {
        DoctorDto dto = modelMapper.map(doctor, DoctorDto.class);
        dto.setFullName(doctor.getFullName());
        if (doctor.getDepartment() != null) {
            dto.setDepartmentId(doctor.getDepartment().getId());
            dto.setDepartmentName(doctor.getDepartment().getName());
        }
        return dto;
    }
}
