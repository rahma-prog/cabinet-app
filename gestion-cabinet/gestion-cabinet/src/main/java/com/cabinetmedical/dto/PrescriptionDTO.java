package com.cabinetmedical.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrescriptionDTO {

    private Long id;
    private String medication;
    private String dosage;
    private String duration;
    private Long consultationId;
}
