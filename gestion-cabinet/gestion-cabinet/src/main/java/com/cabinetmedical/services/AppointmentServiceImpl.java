package com.cabinetmedical.services;

import com.cabinetmedical.dto.AppointmentDTO;
import com.cabinetmedical.entities.Appointment;
import com.cabinetmedical.entities.Consultation;
import com.cabinetmedical.entities.Patient;
import com.cabinetmedical.entities.User;
import com.cabinetmedical.enums.AppointmentStatus;
import com.cabinetmedical.enums.Role;
import com.cabinetmedical.mappers.AppointmentMapper;
import com.cabinetmedical.repositories.AppointmentRepository;
import com.cabinetmedical.repositories.ConsultationRepository;
import com.cabinetmedical.repositories.PatientRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final ConsultationRepository consultationRepository;
    private final AppointmentMapper appointmentMapper;

    @Override
    public AppointmentDTO create(AppointmentDTO dto, User user) {
        if (user.getRole() != Role.PATIENT && user.getRole() != Role.SECRETARY) {
            throw new AccessDeniedException("Only patients or secretaries can create appointments. Your role: " + user.getRole());
        }

        if (appointmentRepository.existsByDateTime(dto.getDateTime())) {
            throw new IllegalStateException("Time slot " + dto.getDateTime() + " is already booked");
        }

        Patient patient = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new EntityNotFoundException("Patient not found with ID: " + dto.getPatientId()));

        Appointment appointment = appointmentMapper.toEntity(dto, patient);
        appointment.setStatus(AppointmentStatus.PENDING);

        // Optional: move past dates to future for testing
        if (appointment.getDateTime().isBefore(LocalDateTime.now())) {
            appointment.setDateTime(appointment.getDateTime().plusDays(1));
        }

        return appointmentMapper.toDTO(appointmentRepository.save(appointment));
    }

    @Override
    public AppointmentDTO update(Long id, AppointmentDTO dto, User user) {
        if (user.getRole() != Role.SECRETARY) {
            throw new AccessDeniedException("Only secretary can update appointments");
        }

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Appointment not found"));

        appointment.setDateTime(dto.getDateTime());
        appointment.setStatus(dto.getStatus()); // allow status update

        return appointmentMapper.toDTO(appointmentRepository.save(appointment));
    }

    @Override
    public void cancel(Long id, User user) {
        if (user.getRole() != Role.SECRETARY) {
            throw new AccessDeniedException("Only secretary can cancel appointments");
        }

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Appointment not found"));

        appointment.setStatus(AppointmentStatus.CANCELED);
        appointmentRepository.save(appointment);
    }

    @Override
    public List<AppointmentDTO> getDoctorSchedule() {
        List<Appointment> appointments = appointmentRepository.findAll();
//        updatePastAppointmentsStatus(appointments);
        return appointments.stream().map(appointmentMapper::toDTO).toList();
    }

    @Override
    public List<AppointmentDTO> getPatientAppointments(Long patientId) {
        List<Appointment> appointments = appointmentRepository.findByPatientId(patientId);
        updatePastAppointmentsStatus(appointments);
        return appointments.stream().map(appointmentMapper::toDTO).toList();
    }

    /**
     * Auto-update past appointments if a consultation exists
     */
    private void updatePastAppointmentsStatus(List<Appointment> appointments) {
        LocalDateTime now = LocalDateTime.now();
        for (Appointment appt : appointments) {
            if (appt.getDateTime().isBefore(now) &&
                    (appt.getStatus() == AppointmentStatus.PENDING || appt.getStatus() == AppointmentStatus.CONFIRMED)) {

                Consultation consultation = consultationRepository.findByAppointmentId(appt.getId()).orElse(null);
                if (consultation != null && consultation.getStatus() != null &&
                        consultation.getStatus().name().equals("COMPLETED")) {
                    appt.setStatus(AppointmentStatus.COMPLETED);
                    appointmentRepository.save(appt);
                }
            }
        }
    }

    /**
     * Optional scheduled task to auto-update all past appointments daily at midnight
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void autoUpdatePastAppointments() {
        List<Appointment> pastAppointments = appointmentRepository.findByDateTimeBefore(LocalDateTime.now());
        updatePastAppointmentsStatus(pastAppointments);
    }




}
