package com.cabinetmedical.mappers;

import com.cabinetmedical.dto.AppointmentDTO;
import com.cabinetmedical.entities.Appointment;
import com.cabinetmedical.entities.Patient;
import org.springframework.stereotype.Component;

@Component
public class AppointmentMapper {

    public Appointment toEntity(AppointmentDTO dto, Patient patient) {
        return Appointment.builder()
                .id(dto.getId())
                .dateTime(dto.getDateTime())
                .status(dto.getStatus())
                .patient(patient)
                .build();
    }

    public AppointmentDTO toDTO(Appointment entity) {
        return AppointmentDTO.builder()
                .id(entity.getId())
                .dateTime(entity.getDateTime())
                .status(entity.getStatus())
                .patientId(entity.getPatient().getId())
                .build();
    }
}

