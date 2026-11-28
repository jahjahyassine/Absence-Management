package com.ensam.gestionabsence.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class StatistiqueEtudiantDto {

    private int total;
    private double heures;
    private int justifiees;
    private int nonJustifiees;
}
