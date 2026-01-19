package com.cabinetmedical.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "prescriptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false)
    private String medication;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false)
    private String dosage;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false)
    private String duration;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "consultation_id", nullable = false)
    private Consultation consultation;
}
