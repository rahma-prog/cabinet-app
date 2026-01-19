package com.cabinetmedical.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class InvoiceDTO {

    private Long id;
    private Double amount;
    private String status;
    private Long consultationId;
    
    // Additional fields for complete invoice information
    private String patientName;
    private LocalDate invoiceDate;
    private LocalDateTime appointmentDateTime;
}
