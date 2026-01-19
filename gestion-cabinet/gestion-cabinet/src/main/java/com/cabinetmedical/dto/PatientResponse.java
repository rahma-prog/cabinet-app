package com.cabinetmedical.dto;

import com.cabinetmedical.enums.Gender;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
public class PatientResponse {

    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private LocalDate birthDate;
    private Gender gender;
    private String address;
}
