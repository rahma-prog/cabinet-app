package com.cabinetmedical.repositories;

import com.cabinetmedical.entities.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    List<Prescription> findByConsultationId(Long consultationId);
}