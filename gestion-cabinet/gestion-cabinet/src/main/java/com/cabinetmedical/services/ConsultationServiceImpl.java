package com.cabinetmedical.services;

import com.cabinetmedical.dto.ConsultationDTO;
import com.cabinetmedical.dto.PrescriptionDTO;
import com.cabinetmedical.entities.Appointment;
import com.cabinetmedical.entities.Consultation;
import com.cabinetmedical.entities.Prescription;
import com.cabinetmedical.enums.ConsultationStatus;
import com.cabinetmedical.mappers.ConsultationMapper;
import com.cabinetmedical.repositories.AppointmentRepository;
import com.cabinetmedical.repositories.ConsultationRepository;
import com.cabinetmedical.repositories.PrescriptionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;


import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ConsultationServiceImpl implements ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final ConsultationMapper consultationMapper;

    @Override
    public ConsultationDTO startConsultation(Long appointmentId) {

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new EntityNotFoundException("Appointment not found"));

        if (consultationRepository.findByAppointmentId(appointmentId).isPresent()) {
            throw new IllegalStateException("Consultation already exists");
        }

        Consultation consultation = Consultation.builder()
                .dateTime(LocalDateTime.now())
                .status(ConsultationStatus.IN_PROGRESS)
                .appointment(appointment)
                .build();

        return consultationMapper.toDTO(consultationRepository.save(consultation));
    }

    @Override
    public ConsultationDTO writeMedicalReport(Long consultationId, String report) {

        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new EntityNotFoundException("Consultation not found"));

        consultation.setMedicalReport(report);
        return consultationMapper.toDTO(consultationRepository.save(consultation));
    }

    @Override
    public ConsultationDTO completeConsultation(Long consultationId) {

        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new EntityNotFoundException("Consultation not found"));

        consultation.setStatus(ConsultationStatus.COMPLETED);
        return consultationMapper.toDTO(consultationRepository.save(consultation));
    }

    @Override
    public PrescriptionDTO prescribeTreatment(PrescriptionDTO dto) {

        Consultation consultation = consultationRepository.findById(dto.getConsultationId())
                .orElseThrow(() -> new EntityNotFoundException("Consultation not found"));

        Prescription prescription = Prescription.builder()
                .medication(dto.getMedication())
                .dosage(dto.getDosage())
                .duration(dto.getDuration())
                .consultation(consultation)
                .build();

        prescriptionRepository.save(prescription);
        return dto;
    }

    @Override
    public List<ConsultationDTO> getAllConsultations() {
        return consultationRepository.findAll()
                .stream()
                .map(consultationMapper::toDTO)
                .toList();
    }

}
