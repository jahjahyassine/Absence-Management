package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Classe;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ClasseService {

    List<Classe> lister();

    Page<Classe> rechercher(String keyword, int page, int taille);

    Classe trouver(Long id);

    void enregistrer(Classe c);

    void supprimer(Long id);
}
