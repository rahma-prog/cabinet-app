package com.cabinetmedical.controllers;

import com.cabinetmedical.dto.SecretaryDTO;
import com.cabinetmedical.entities.User;
import com.cabinetmedical.enums.Role;
import com.cabinetmedical.enums.Status;  // Add this
import com.cabinetmedical.repositories.UserRepository;
import com.cabinetmedical.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/secretaries")
@RequiredArgsConstructor
public class SecretaryController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityUtils securityUtils;

    // Get only ACTIVE secretaries
    @GetMapping("/active")
    @PreAuthorize("hasRole('DOCTOR')")
    public List<SecretaryDTO> getActiveSecretaries() {
        return userRepository.findByRoleAndStatus(Role.SECRETARY, Status.ACTIVE).stream()
                .map(this::convertToDTO)
                .toList();
    }

    @GetMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public List<SecretaryDTO> getAllSecretaries() {
        return userRepository.findByRole(Role.SECRETARY).stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Get secretaries by status
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('DOCTOR')")
    public List<SecretaryDTO> getSecretariesByStatus(@PathVariable String status) {
        Status statusEnum = Status.valueOf(status.toUpperCase());
        return userRepository.findByRoleAndStatus(Role.SECRETARY, statusEnum).stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Change secretary status
    @PutMapping("/{id}/status/{status}")
    @PreAuthorize("hasRole('DOCTOR')")
    public SecretaryDTO changeSecretaryStatus(@PathVariable Long id,
                                              @PathVariable String status) {
        User secretary = userRepository.findById(id)
                .filter(user -> user.getRole() == Role.SECRETARY)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Secretary not found"));

        Status newStatus = Status.valueOf(status.toUpperCase());
        secretary.setStatus(newStatus);

        User updatedSecretary = userRepository.save(secretary);
        return convertToDTO(updatedSecretary);
    }

    // Create new secretary (always ACTIVE by default)
    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public SecretaryDTO createSecretary(@RequestBody SecretaryDTO secretaryDTO) {
        if (userRepository.findByEmail(secretaryDTO.getEmail()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already exists");
        }

        User secretary = User.builder()
                .firstName(secretaryDTO.getFirstName())
                .lastName(secretaryDTO.getLastName())
                .email(secretaryDTO.getEmail())
                .phone(secretaryDTO.getPhone())
                .password(passwordEncoder.encode(secretaryDTO.getPassword()))
                .role(Role.SECRETARY)
                .status(Status.ACTIVE)  // Always ACTIVE when created
                .build();

        User savedSecretary = userRepository.save(secretary);
        return convertToDTO(savedSecretary);
    }

    private SecretaryDTO convertToDTO(User user) {
        return SecretaryDTO.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .status(user.getStatus().name())  // Include status
                .creationDate(user.getCreationDate())
                .build();
    }
}