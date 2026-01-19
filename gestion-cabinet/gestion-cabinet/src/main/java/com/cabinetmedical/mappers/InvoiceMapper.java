package com.cabinetmedical.mappers;

import com.cabinetmedical.dto.InvoiceDTO;
import com.cabinetmedical.entities.Consultation;
import com.cabinetmedical.entities.Invoice;
import org.springframework.stereotype.Component;

@Component
public class InvoiceMapper {

    public InvoiceDTO toDTO(Invoice invoice) {
        Consultation consultation = invoice.getConsultation();
        String patientName = null;
        java.time.LocalDateTime appointmentDateTime = null;
        
        if (consultation != null && consultation.getAppointment() != null) {
            if (consultation.getAppointment().getPatient() != null 
                && consultation.getAppointment().getPatient().getUser() != null) {
                var user = consultation.getAppointment().getPatient().getUser();
                patientName = user.getFirstName() + " " + user.getLastName();
            }
            appointmentDateTime = consultation.getAppointment().getDateTime();
        }
        
        return InvoiceDTO.builder()
                .id(invoice.getId())
                .amount(invoice.getAmount())
                .status(String.valueOf(invoice.getStatus()))
                .consultationId(consultation != null ? consultation.getId() : null)
                .patientName(patientName)
                .invoiceDate(invoice.getDate())
                .appointmentDateTime(appointmentDateTime)
                .build();
    }
}
