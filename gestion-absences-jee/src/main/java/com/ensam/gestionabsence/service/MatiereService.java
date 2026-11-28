package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Matiere;
import org.springframework.data.domain.Page;

import java.util.List;

public interface MatiereService {

    List<Matiere> lister();

    Page<Matiere> rechercher(String keyword, int page, int taille);

    Matiere trouver(Long id);

    void enregistrer(Matiere m);

    void supprimer(Long id);
}
