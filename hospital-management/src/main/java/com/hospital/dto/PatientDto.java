package com.hospital.dto;

import com.hospital.enums.BloodGroup;
import com.hospital.enums.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PatientDto {

    private Long id;
    private String patientId;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotNull(message = "Date of birth is required")
    private LocalDate dateOfBirth;

    private Gender gender;
    private BloodGroup bloodGroup;

    @Email
    private String email;

    private String phone;
    private String address;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String allergies;
    private boolean active;
    private LocalDateTime registeredAt;

    // Computed
    private String fullName;
    private int age;
}
