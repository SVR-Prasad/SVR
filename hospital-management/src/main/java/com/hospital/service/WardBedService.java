package com.hospital.service;

import com.hospital.entity.Bed;
import com.hospital.entity.Department;
import com.hospital.entity.Ward;
import com.hospital.enums.BedStatus;
import com.hospital.exception.BadRequestException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.BedRepository;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.WardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class WardBedService {

    @Autowired private WardRepository wardRepository;
    @Autowired private BedRepository bedRepository;
    @Autowired private DepartmentRepository departmentRepository;

    // ─── Ward ─────────────────────────────────────────────────────────────────

    public Ward createWard(String wardNumber, String name, String type,
                           int totalBeds, Long departmentId) {
        Department dept = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        Ward ward = Ward.builder()
                .wardNumber(wardNumber)
                .name(name)
                .type(type)
                .totalBeds(totalBeds)
                .department(dept)
                .active(true)
                .build();

        return wardRepository.save(ward);
    }

    public List<Ward> getAllWards() {
        return wardRepository.findByActiveTrue();
    }

    public Ward getWardById(Long id) {
        return wardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ward not found: " + id));
    }

    public List<Ward> getWardsByDepartment(Long departmentId) {
        return wardRepository.findByDepartmentId(departmentId);
    }

    // ─── Bed ──────────────────────────────────────────────────────────────────

    public Bed createBed(String bedNumber, String bedType, Double chargePerDay, Long wardId) {
        Ward ward = getWardById(wardId);
        Bed bed = Bed.builder()
                .bedNumber(bedNumber)
                .bedType(bedType)
                .status(BedStatus.AVAILABLE)
                .chargePerDay(chargePerDay)
                .ward(ward)
                .build();
        return bedRepository.save(bed);
    }

    public List<Bed> getBedsByWard(Long wardId) {
        return bedRepository.findByWardId(wardId);
    }

    public List<Bed> getAvailableBeds() {
        return bedRepository.findByStatus(BedStatus.AVAILABLE);
    }

    public List<Bed> getAvailableBedsByWard(Long wardId) {
        return bedRepository.findByWardIdAndStatus(wardId, BedStatus.AVAILABLE);
    }

    public Bed getBedById(Long id) {
        return bedRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bed not found: " + id));
    }

    public Bed updateBedStatus(Long bedId, BedStatus status) {
        Bed bed = getBedById(bedId);
        bed.setStatus(status);
        return bedRepository.save(bed);
    }

    public void occupyBed(Long bedId) {
        Bed bed = getBedById(bedId);
        if (bed.getStatus() != BedStatus.AVAILABLE) {
            throw new BadRequestException("Bed " + bed.getBedNumber() + " is not available");
        }
        bed.setStatus(BedStatus.OCCUPIED);
        bedRepository.save(bed);
    }

    public void releaseBed(Long bedId) {
        Bed bed = getBedById(bedId);
        bed.setStatus(BedStatus.AVAILABLE);
        bedRepository.save(bed);
    }

    public long countAvailableBeds() {
        return bedRepository.countAvailableBeds();
    }

    public long countOccupiedBeds() {
        return bedRepository.countOccupiedBeds();
    }
}
