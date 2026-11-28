package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Justificatif;
import com.ensam.gestionabsence.dao.enums.StatutJustificatif;
import com.ensam.gestionabsence.dto.JustificatifForm;
import org.springframework.core.io.Resource;

import java.util.List;

public interface JustificatifService {

    void soumettre(String email, JustificatifForm f);

    List<Justificatif> listerPourEtudiant(String email);

    List<Justificatif> listerPourAdmin(StatutJustificatif statutOuNull);

    Justificatif trouver(Long id);

    void traiter(Long id, boolean accepte, String commentaire, String adminEmail);

    Resource chargerFichier(Long id, String email);
}
