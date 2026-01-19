package com.cabinetmedical.services;

import com.cabinetmedical.dto.ConsultationDTO;
import com.cabinetmedical.dto.PrescriptionDTO;

import java.util.List;

public interface ConsultationService {
    ConsultationDTO startConsultation(Long appointmentId);
    ConsultationDTO writeMedicalReport(Long consultationId, String report);
    ConsultationDTO completeConsultation(Long consultationId);
    PrescriptionDTO prescribeTreatment(PrescriptionDTO dto);
    List<ConsultationDTO> getAllConsultations();

}
