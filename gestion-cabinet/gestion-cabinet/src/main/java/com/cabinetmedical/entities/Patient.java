package com.cabinetmedical.entities;

import com.cabinetmedical.enums.Gender;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "patients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Patient {

    @Id
    private Long id;

    @NotNull
    @Past
    @Column(nullable = false)
    private LocalDate birthDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    @NotBlank
    @Size(max = 200)
    @Column(nullable = false)
    private String address;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;
}
