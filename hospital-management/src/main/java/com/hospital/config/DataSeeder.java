package com.hospital.config;

import com.hospital.entity.*;
import com.hospital.enums.*;
import com.hospital.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired private UserRepository userRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private WardRepository wardRepository;
    @Autowired private BedRepository bedRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return; // Already seeded

        // ── Users ────────────────────────────────────────────────────────────
        userRepository.save(User.builder().username("admin")
                .email("admin@hospital.com")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN).enabled(true).build());

        userRepository.save(User.builder().username("doctor1")
                .email("doctor1@hospital.com")
                .password(passwordEncoder.encode("doctor123"))
                .role(Role.DOCTOR).enabled(true).build());

        userRepository.save(User.builder().username("receptionist1")
                .email("receptionist@hospital.com")
                .password(passwordEncoder.encode("recep123"))
                .role(Role.RECEPTIONIST).enabled(true).build());

        // ── Departments ──────────────────────────────────────────────────────
        Department cardio = departmentRepository.save(Department.builder()
                .name("Cardiology").description("Heart and cardiovascular care")
                .headDoctor("Dr. Rajan Kumar").floorNumber(2).active(true).build());

        Department ortho = departmentRepository.save(Department.builder()
                .name("Orthopedics").description("Bone, joint, and muscle care")
                .headDoctor("Dr. Priya Nair").floorNumber(3).active(true).build());

        Department neuro = departmentRepository.save(Department.builder()
                .name("Neurology").description("Brain and nervous system")
                .headDoctor("Dr. Arun Singh").floorNumber(4).active(true).build());

        Department general = departmentRepository.save(Department.builder()
                .name("General Medicine").description("General outpatient care")
                .headDoctor("Dr. Meena Raj").floorNumber(1).active(true).build());

        // ── Doctors ──────────────────────────────────────────────────────────
        doctorRepository.save(Doctor.builder()
                .doctorId("DOC-CARD001").firstName("Rajan").lastName("Kumar")
                .specialization("Cardiologist").qualification("MD, DM Cardiology")
                .experienceYears(15).gender(Gender.MALE)
                .email("rajan.kumar@hospital.com").phone("9876543210")
                .consultationFee(800.0).availableFrom("09:00").availableTo("17:00")
                .availableDays("MON,TUE,WED,THU,FRI")
                .department(cardio).active(true).build());

        doctorRepository.save(Doctor.builder()
                .doctorId("DOC-ORTH001").firstName("Priya").lastName("Nair")
                .specialization("Orthopedic Surgeon").qualification("MS Orthopedics")
                .experienceYears(10).gender(Gender.FEMALE)
                .email("priya.nair@hospital.com").phone("9876543211")
                .consultationFee(700.0).availableFrom("10:00").availableTo("18:00")
                .availableDays("MON,WED,FRI")
                .department(ortho).active(true).build());

        doctorRepository.save(Doctor.builder()
                .doctorId("DOC-GEN001").firstName("Meena").lastName("Raj")
                .specialization("General Physician").qualification("MBBS, MD")
                .experienceYears(8).gender(Gender.FEMALE)
                .email("meena.raj@hospital.com").phone("9876543212")
                .consultationFee(400.0).availableFrom("08:00").availableTo("16:00")
                .availableDays("MON,TUE,WED,THU,FRI,SAT")
                .department(general).active(true).build());

        // ── Wards & Beds ─────────────────────────────────────────────────────
        Ward generalWard = wardRepository.save(Ward.builder()
                .wardNumber("W-GEN-01").name("General Ward").type("General")
                .totalBeds(10).department(general).active(true).build());

        Ward icuWard = wardRepository.save(Ward.builder()
                .wardNumber("W-ICU-01").name("ICU").type("Intensive Care")
                .totalBeds(5).department(cardio).active(true).build());

        Ward privateWard = wardRepository.save(Ward.builder()
                .wardNumber("W-PVT-01").name("Private Ward").type("Private")
                .totalBeds(6).department(general).active(true).build());

        // General ward beds
        for (int i = 1; i <= 10; i++) {
            bedRepository.save(Bed.builder()
                    .bedNumber("GEN-" + String.format("%02d", i))
                    .bedType("General").status(BedStatus.AVAILABLE)
                    .chargePerDay(500.0).ward(generalWard).build());
        }

        // ICU beds
        for (int i = 1; i <= 5; i++) {
            bedRepository.save(Bed.builder()
                    .bedNumber("ICU-" + String.format("%02d", i))
                    .bedType("ICU").status(BedStatus.AVAILABLE)
                    .chargePerDay(3000.0).ward(icuWard).build());
        }

        // Private ward beds
        for (int i = 1; i <= 6; i++) {
            bedRepository.save(Bed.builder()
                    .bedNumber("PVT-" + String.format("%02d", i))
                    .bedType("Private").status(BedStatus.AVAILABLE)
                    .chargePerDay(2000.0).ward(privateWard).build());
        }

        System.out.println("✅ Hospital Management System — sample data seeded successfully!");
        System.out.println("   Admin login  → username: admin     / password: admin123");
        System.out.println("   Doctor login → username: doctor1   / password: doctor123");
        System.out.println("   Recep login  → username: receptionist1 / password: recep123");
        System.out.println("   Swagger UI   → http://localhost:8080/swagger-ui.html");
    }
}
