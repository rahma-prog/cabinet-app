package com.cabinetmedical.mappers;

import com.cabinetmedical.dto.PatientRequest;
import com.cabinetmedical.dto.PatientResponse;
import com.cabinetmedical.entities.Patient;
import com.cabinetmedical.entities.User;
import com.cabinetmedical.enums.Role;
import org.springframework.stereotype.Component;

@Component
public class PatientMapper {

    // 🔹 Request ➜ User
    public User toUser(PatientRequest request) {
        return User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(request.getPassword())
                .role(Role.PATIENT)
                .build();
    }

    // 🔹 Request ➜ Patient
    public Patient toPatient(PatientRequest request, User user) {
        return Patient.builder()
                .user(user)
                .birthDate(request.getBirthDate())
                .gender(request.getGender())
                .address(request.getAddress())
                .build();
    }

    // 🔹 Patient ➜ Response
    public PatientResponse toResponse(Patient patient) {
        return PatientResponse.builder()
                .id(patient.getId())
                .fullName(
                        patient.getUser().getFirstName() + " " +
                                patient.getUser().getLastName()
                )
                .email(patient.getUser().getEmail())
                .phone(patient.getUser().getPhone())
                .birthDate(patient.getBirthDate())
                .gender(patient.getGender())
                .address(patient.getAddress())
                .build();
    }
}
