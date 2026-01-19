package com.cabinetmedical.dto;

import com.cabinetmedical.enums.AppointmentStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class AppointmentDTO {

    private Long id;

    @NotNull
    @Future
    private LocalDateTime dateTime;

    private AppointmentStatus status;

    @NotNull
    private Long patientId;
}
