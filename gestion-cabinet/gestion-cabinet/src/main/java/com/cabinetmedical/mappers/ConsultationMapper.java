package com.cabinetmedical.mappers;

import com.cabinetmedical.dto.ConsultationDTO;
import com.cabinetmedical.entities.Appointment;
import com.cabinetmedical.entities.Consultation;
import org.springframework.stereotype.Component;

@Component
public class ConsultationMapper {

    public Consultation toEntity(ConsultationDTO dto, Appointment appointment) {
        return Consultation.builder()
                .id(dto.getId())
                .dateTime(dto.getDateTime())
                .medicalReport(dto.getMedicalReport())
                .status(dto.getStatus())
                .appointment(appointment)
                .build();
    }

    public ConsultationDTO toDTO(Consultation entity) {
        if (entity == null) return null;

        ConsultationDTO dto = ConsultationDTO.builder()
                .id(entity.getId())
                .dateTime(entity.getDateTime())
                .medicalReport(entity.getMedicalReport())
                .status(entity.getStatus())
                .appointmentId(entity.getAppointment().getId())
                .build();

        // Populate patient name and appointment date
        if (entity.getAppointment() != null) {
            if (entity.getAppointment().getPatient() != null) {
                dto.setPatientName(
                        entity.getAppointment().getPatient().getUser().getFirstName() + " " +
                                entity.getAppointment().getPatient().getUser().getLastName()
                );
            }

            dto.setAppointmentDateTime(entity.getAppointment().getDateTime());
        }

        return dto;
    }
}
