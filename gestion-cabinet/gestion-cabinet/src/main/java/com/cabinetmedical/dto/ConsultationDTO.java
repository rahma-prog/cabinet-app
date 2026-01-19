package com.cabinetmedical.dto;

import com.cabinetmedical.enums.ConsultationStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ConsultationDTO {

    private Long id;
    private LocalDateTime dateTime;
    private String medicalReport;
    private ConsultationStatus status;
    private Long appointmentId;

    // ConsultationDTO.java additions
    private String patientName;
    private String doctorName;
    private LocalDateTime appointmentDateTime;

}
