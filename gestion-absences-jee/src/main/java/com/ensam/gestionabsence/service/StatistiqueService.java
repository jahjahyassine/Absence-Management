package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dto.StatistiqueEnseignantDto;
import com.ensam.gestionabsence.dto.StatistiqueEtudiantDto;
import com.ensam.gestionabsence.dto.StatistiqueGlobaleDto;

public interface StatistiqueService {

    StatistiqueEtudiantDto pourEtudiant(String email);

    StatistiqueEnseignantDto pourEnseignant(String email);

    StatistiqueGlobaleDto globales();
}
