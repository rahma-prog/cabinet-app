package com.cabinetmedical.services;

import com.cabinetmedical.dto.InvoiceDTO;

import java.util.List;

public interface InvoiceService {
    InvoiceDTO createInvoice(InvoiceDTO dto);
    List<InvoiceDTO> getInvoicesByPatient(Long patientId);
    List<InvoiceDTO> getAllInvoices();
}
