package com.cabinetmedical.controllers;

import com.cabinetmedical.dto.PrescriptionDTO;
import com.cabinetmedical.services.ConsultationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {

    private final ConsultationService consultationService;

    @PostMapping
    public PrescriptionDTO create(@RequestBody PrescriptionDTO dto) {
        return consultationService.prescribeTreatment(dto);
    }
}