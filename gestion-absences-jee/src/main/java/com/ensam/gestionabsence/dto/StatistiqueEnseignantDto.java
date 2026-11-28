package com.ensam.gestionabsence.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
@NoArgsConstructor
public class StatistiqueEnseignantDto {

    private long total;
    private Map<String, Long> absencesParClasse = new LinkedHashMap<>();
    private Map<String, Long> absencesParMatiere = new LinkedHashMap<>();
    private Map<String, Long> absencesParPeriode = new LinkedHashMap<>();
    private Map<String, Long> topEtudiants = new LinkedHashMap<>();
}
