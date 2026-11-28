package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Enseignant;
import com.ensam.gestionabsence.dto.EnseignantForm;
import org.springframework.data.domain.Page;

public interface EnseignantService {

    Page<Enseignant> rechercher(String keyword, int page, int taille);

    Enseignant trouver(Long id);

    void creer(EnseignantForm f);

    void modifier(Long id, EnseignantForm f);

    void basculerActif(Long id);
}
