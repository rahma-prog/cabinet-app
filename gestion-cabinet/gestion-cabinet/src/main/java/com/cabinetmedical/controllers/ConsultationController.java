package com.cabinetmedical.controllers;

import com.cabinetmedical.dto.ConsultationDTO;
import com.cabinetmedical.services.ConsultationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/consultations")
@RequiredArgsConstructor
public class ConsultationController {

    private final ConsultationService consultationService;

    @PostMapping("/start/{appointmentId}")
    public ConsultationDTO start(@PathVariable Long appointmentId) {
        return consultationService.startConsultation(appointmentId);
    }

    @PutMapping("/{id}/report")
    public ConsultationDTO report(@PathVariable Long id,
                                  @RequestBody String report) {
        return consultationService.writeMedicalReport(id, report);
    }

    @PutMapping("/{id}/complete")
    public ConsultationDTO complete(@PathVariable Long id) {
        return consultationService.completeConsultation(id);
    }

    @GetMapping
    public List<ConsultationDTO> getAll() {
        return consultationService.getAllConsultations();
    }

}
