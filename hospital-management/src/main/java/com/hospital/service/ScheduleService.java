package com.hospital.service;

import com.hospital.entity.Doctor;
import com.hospital.entity.Schedule;
import com.hospital.exception.BadRequestException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.ScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ScheduleService {

    @Autowired private ScheduleRepository scheduleRepository;
    @Autowired private DoctorService doctorService;

    public Schedule createSchedule(Long doctorId, LocalDate date, String startTime,
                                   String endTime, int maxPatients, String notes) {
        Doctor doctor = doctorService.findById(doctorId);

        // Check for duplicate schedule
        List<Schedule> existing = scheduleRepository.findByDoctorIdAndScheduleDate(doctorId, date);
        if (!existing.isEmpty()) {
            throw new BadRequestException("Doctor already has a schedule for " + date);
        }

        Schedule schedule = Schedule.builder()
                .doctor(doctor)
                .scheduleDate(date)
                .startTime(java.time.LocalTime.parse(startTime))
                .endTime(java.time.LocalTime.parse(endTime))
                .maxPatients(maxPatients)
                .bookedCount(0)
                .available(true)
                .notes(notes)
                .build();

        return scheduleRepository.save(schedule);
    }

    public List<Schedule> getDoctorSchedules(Long doctorId) {
        return scheduleRepository.findByDoctorId(doctorId);
    }

    public List<Schedule> getAvailableSchedules(Long doctorId) {
        return scheduleRepository.findAvailableSchedules(doctorId, LocalDate.now());
    }

    public Schedule getById(Long id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found: " + id));
    }

    public void toggleAvailability(Long id) {
        Schedule schedule = getById(id);
        schedule.setAvailable(!schedule.isAvailable());
        scheduleRepository.save(schedule);
    }

    public void incrementBooking(Long scheduleId) {
        Schedule schedule = getById(scheduleId);
        if (!schedule.hasCapacity()) {
            throw new BadRequestException("No slots available for this schedule");
        }
        schedule.setBookedCount(schedule.getBookedCount() + 1);
        if (schedule.getBookedCount() >= schedule.getMaxPatients()) {
            schedule.setAvailable(false);
        }
        scheduleRepository.save(schedule);
    }

    public void deleteSchedule(Long id) {
        Schedule schedule = getById(id);
        scheduleRepository.delete(schedule);
    }
}
