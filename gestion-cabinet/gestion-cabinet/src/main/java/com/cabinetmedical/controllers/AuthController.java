package com.cabinetmedical.controllers;

import com.cabinetmedical.dto.AuthResponse;
import com.cabinetmedical.dto.LoginRequest;
import com.cabinetmedical.entities.Patient;
import com.cabinetmedical.entities.User;
import com.cabinetmedical.enums.Role;
import com.cabinetmedical.repositories.PatientRepository;
import com.cabinetmedical.repositories.UserRepository;
import com.cabinetmedical.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        System.out.println("Login attempt for email: " + request.getEmail());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        System.out.println("User found: " + user.getEmail() + ", Role: " + user.getRole().name());

        String token = jwtService.generateToken(
                (org.springframework.security.core.userdetails.User) authentication.getPrincipal()
        );

        // Get patientId if user is a patient
        // Since Patient uses @MapsId, patient.id = user.id
        Long patientId = null;
        if (user.getRole() == Role.PATIENT) {
            patientId = patientRepository.findById(user.getId())
                    .map(Patient::getId)
                    .orElse(null);
        }

        AuthResponse response = AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole().name())
                .userId(user.getId())
                .patientId(patientId)
                .build();

        System.out.println("Response role: " + response.getRole());
        return response;
    }
}
