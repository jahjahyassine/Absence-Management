package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Seance;
import com.ensam.gestionabsence.dto.SeanceForm;

import java.util.List;

public interface SeanceService {

    List<Seance> listerPourEnseignant(String email);

    Seance trouverPourEnseignant(Long id, String email);

    void creer(String email, SeanceForm f);

    void modifier(Long id, String email, SeanceForm f);

    void annuler(Long id, String email);
}
