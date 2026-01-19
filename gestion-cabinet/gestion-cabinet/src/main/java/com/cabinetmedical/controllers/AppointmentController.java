package com.cabinetmedical.controllers;

import com.cabinetmedical.dto.AppointmentDTO;
import com.cabinetmedical.entities.Patient;
import com.cabinetmedical.entities.User;
import com.cabinetmedical.enums.Role;
import com.cabinetmedical.repositories.PatientRepository;
import com.cabinetmedical.security.SecurityUtils;
import com.cabinetmedical.services.AppointmentService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PatientRepository patientRepository;
    private final SecurityUtils securityUtils;

    @PostMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'SECRETARY')")
    public AppointmentDTO create(@RequestBody AppointmentDTO dto) {
        return appointmentService.create(dto, securityUtils.getCurrentUser());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARY')")
    public AppointmentDTO update(@PathVariable Long id,
                                 @RequestBody AppointmentDTO dto) {
        return appointmentService.update(id, dto, securityUtils.getCurrentUser());
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('SECRETARY')")
    public void cancel(@PathVariable Long id) {
        appointmentService.cancel(id, securityUtils.getCurrentUser());
    }

    @GetMapping("/doctor")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SECRETARY')")
    public List<AppointmentDTO> doctorSchedule() {
        return appointmentService.getDoctorSchedule();
    }

    /**
     * Secure endpoint for patients to get their own appointments only.
     * The patient identity is derived from the JWT token.
     * Note: Patient uses @MapsId so patient.id = user.id
     */
    @GetMapping("/patient/me")
    @PreAuthorize("hasRole('PATIENT')")
    public List<AppointmentDTO> getMyAppointments() {
        try {
            System.out.println("=== /patient/me endpoint called ===");
            
            User currentUser = securityUtils.getCurrentUser();
            System.out.println("Current user: " + currentUser.getEmail() + ", ID: " + currentUser.getId());
            
            Long userId = currentUser.getId();

            // Since Patient uses @MapsId, patient.id = user.id
            Patient patient = patientRepository.findById(userId)
                    .orElseThrow(() -> new EntityNotFoundException("Patient not found for userId: " + userId));
            
            System.out.println("Patient found with ID: " + patient.getId());

            List<AppointmentDTO> appointments = appointmentService.getPatientAppointments(patient.getId());
            System.out.println("Found " + appointments.size() + " appointments");
            
            return appointments;
        } catch (Exception e) {
            System.err.println("Error in /patient/me: " + e.getClass().getName() + ": " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * Endpoint for secretaries/doctors to view any patient's appointments.
     * Only accessible by SECRETARY or DOCTOR roles.
     */
    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('SECRETARY', 'DOCTOR')")
    public List<AppointmentDTO> patientAppointments(@PathVariable Long patientId) {
        return appointmentService.getPatientAppointments(patientId);
    }
}
