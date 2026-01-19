package com.cabinetmedical.repositories;

import com.cabinetmedical.entities.Appointment;
import com.cabinetmedical.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByDateTimeBetween(LocalDateTime start, LocalDateTime end);

    List<Appointment> findByPatientId(Long patientId);

    boolean existsByDateTime(LocalDateTime dateTime);

    List<Appointment> findByDateTimeBefore(LocalDateTime dateTime);
}