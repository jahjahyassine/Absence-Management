package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Affectation;

import java.util.List;

public interface AffectationService {

    List<Affectation> lister();

    List<Affectation> listerPourEnseignant(String email);

    void creer(Long enseignantId, Long classeId, Long matiereId);

    void supprimer(Long id);
}
