package com.cabinetmedical.services;

import com.cabinetmedical.dto.InvoiceDTO;
import com.cabinetmedical.entities.Consultation;
import com.cabinetmedical.entities.Invoice;
import com.cabinetmedical.enums.InvoiceStatus;
import com.cabinetmedical.mappers.InvoiceMapper;
import com.cabinetmedical.repositories.ConsultationRepository;
import com.cabinetmedical.repositories.InvoiceRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ConsultationRepository consultationRepository;
    private final InvoiceMapper invoiceMapper;

    @Override
    public InvoiceDTO createInvoice(InvoiceDTO dto) {

        invoiceRepository.findByConsultationId(dto.getConsultationId())
                .ifPresent(invoice -> {
                    throw new IllegalStateException(
                            "Une facture existe déjà pour cette consultation"
                    );
                });

        Consultation consultation = consultationRepository.findById(dto.getConsultationId())
                .orElseThrow(() -> new EntityNotFoundException("Consultation not found"));

        Invoice invoice = Invoice.builder()
                .amount(dto.getAmount())
                .status(InvoiceStatus.valueOf(dto.getStatus()))
                .consultation(consultation)
                .date(LocalDate.now())
                .build();

        return invoiceMapper.toDTO(invoiceRepository.save(invoice));
    }

    @Override
    public List<InvoiceDTO> getInvoicesByPatient(Long patientId) {

        return invoiceRepository.findByConsultationAppointmentPatientId(patientId)
                .stream()
                .map(invoiceMapper::toDTO)
                .toList();
    }

    @Override
    public List<InvoiceDTO> getAllInvoices() {
        return invoiceRepository.findAll()
                .stream()
                .map(invoiceMapper::toDTO)
                .toList();
    }

}
