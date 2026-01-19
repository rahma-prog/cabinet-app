package com.cabinetmedical.services;

import com.cabinetmedical.dto.PatientRequest;
import com.cabinetmedical.dto.PatientResponse;
import com.cabinetmedical.entities.Patient;
import com.cabinetmedical.entities.User;
import com.cabinetmedical.enums.Role;
import com.cabinetmedical.mappers.PatientMapper;
import com.cabinetmedical.repositories.PatientRepository;
import com.cabinetmedical.repositories.UserRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final PatientMapper patientMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public PatientResponse createPatient(PatientRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.PATIENT)
                .build();

        userRepository.save(user);

        Patient patient = patientMapper.toPatient(request, user);
        patientRepository.save(patient);

        return patientMapper.toResponse(patient);
    }

    @Override
    public PatientResponse updatePatient(Long id, PatientRequest request) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found"));

        User user = patient.getUser();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());

        userRepository.save(user); // <-- Save user changes

        patient.setBirthDate(request.getBirthDate());
        patient.setGender(request.getGender());
        patient.setAddress(request.getAddress());

        patientRepository.save(patient); // <-- Save patient changes

        return patientMapper.toResponse(patient);
    }


    @Override
    public List<PatientResponse> getAllPatients() {
        return patientRepository.findAll()
                .stream()
                .map(patientMapper::toResponse)
                .toList();
    }

    @Override
    public PatientResponse getById(Long id) {
        return patientMapper.toResponse(
                patientRepository.findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Patient not found"))
        );
    }


}