package com.cabinetmedical.repositories;

import com.cabinetmedical.entities.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByConsultationId(Long consultationId);

    List<Invoice> findByConsultationAppointmentPatientId(Long patientId);
}
