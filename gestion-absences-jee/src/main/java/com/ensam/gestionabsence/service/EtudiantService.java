package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Etudiant;
import com.ensam.gestionabsence.dto.EtudiantForm;
import org.springframework.data.domain.Page;

public interface EtudiantService {

    Page<Etudiant> rechercher(String keyword, Long classeId, int page, int taille);

    Etudiant trouver(Long id);

    void creer(EtudiantForm f);

    void modifier(Long id, EtudiantForm f);

    void basculerActif(Long id);
}
