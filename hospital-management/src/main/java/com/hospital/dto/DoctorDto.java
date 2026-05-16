package com.hospital.dto;

import com.hospital.enums.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DoctorDto {
    private Long id;
    private String doctorId;

    @NotBlank private String firstName;
    @NotBlank private String lastName;
    @NotBlank private String specialization;

    private String qualification;
    private Integer experienceYears;
    private Gender gender;

    @Email
    private String email;
    private String phone;
    private Double consultationFee;
    private String availableFrom;
    private String availableTo;
    private String availableDays;
    private Long departmentId;
    private String departmentName;
    private boolean active;
    private String fullName;
}
