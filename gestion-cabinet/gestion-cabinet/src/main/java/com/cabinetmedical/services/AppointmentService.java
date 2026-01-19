package com.cabinetmedical.services;

import com.cabinetmedical.dto.AppointmentDTO;
import com.cabinetmedical.entities.User;

import java.util.List;

public interface AppointmentService {
    AppointmentDTO create(AppointmentDTO dto, User user);
    AppointmentDTO update(Long id, AppointmentDTO dto, User user);
    void cancel(Long id, User user);
    List<AppointmentDTO> getDoctorSchedule();
    List<AppointmentDTO> getPatientAppointments(Long patientId);
}