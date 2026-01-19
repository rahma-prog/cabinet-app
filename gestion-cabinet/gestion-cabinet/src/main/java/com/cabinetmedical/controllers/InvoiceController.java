package com.cabinetmedical.controllers;

import com.cabinetmedical.dto.InvoiceDTO;
import com.cabinetmedical.entities.Patient;
import com.cabinetmedical.entities.User;
import com.cabinetmedical.repositories.PatientRepository;
import com.cabinetmedical.security.SecurityUtils;
import com.cabinetmedical.services.InvoiceService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final PatientRepository patientRepository;
    private final SecurityUtils securityUtils;

    @PostMapping
    @PreAuthorize("hasRole('SECRETARY')")
    public InvoiceDTO create(@RequestBody InvoiceDTO dto) {
        return invoiceService.createInvoice(dto);
    }

    /**
     * Secure endpoint for patients to get their own invoices only.
     * The patient identity is derived from the JWT token.
     * Note: Patient uses @MapsId so patient.id = user.id
     */
    @GetMapping("/patient/me")
    @PreAuthorize("hasRole('PATIENT')")
    public List<InvoiceDTO> getMyInvoices() {
        User currentUser = securityUtils.getCurrentUser();
        Long userId = currentUser.getId();

        // Since Patient uses @MapsId, patient.id = user.id
        Patient patient = patientRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found for userId: " + userId));

        return invoiceService.getInvoicesByPatient(patient.getId());
    }

    /**
     * Endpoint for secretaries/doctors to view any patient's invoices.
     * Only accessible by SECRETARY or DOCTOR roles.
     */
    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('SECRETARY', 'DOCTOR')")
    public List<InvoiceDTO> getByPatient(@PathVariable Long patientId) {
        return invoiceService.getInvoicesByPatient(patientId);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SECRETARY', 'DOCTOR')")
    public List<InvoiceDTO> getAllInvoices() {
        return invoiceService.getAllInvoices();
    }
}

