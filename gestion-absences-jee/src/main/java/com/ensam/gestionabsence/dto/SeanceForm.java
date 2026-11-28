package com.ensam.gestionabsence.dto;

import com.ensam.gestionabsence.dao.enums.StatutSeance;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
public class SeanceForm {

    @NotNull
    private Long affectationId;
    @NotNull
    private LocalDate dateSeance;
    @NotNull
    private LocalTime heureDebut;
    @NotNull
    private LocalTime heureFin;
    @NotEmpty
    @Size(max = 50)
    private String salle;
    @NotNull
    private StatutSeance statut;
}
