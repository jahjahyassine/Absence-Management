package com.ensam.gestionabsence.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
@NoArgsConstructor
public class StatistiqueGlobaleDto {

    private long nbEtudiants;
    private long nbAbsences;
    private long justifiees;
    private long nonJustifiees;
    private Map<String, Long> parClasse = new LinkedHashMap<>();
    private Map<String, Long> parMatiere = new LinkedHashMap<>();
    private Map<String, Long> etudiantsTauxEleve = new LinkedHashMap<>();
}
