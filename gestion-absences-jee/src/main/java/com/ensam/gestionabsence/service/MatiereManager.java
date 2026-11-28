package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Matiere;
import com.ensam.gestionabsence.dao.repositories.AffectationRepository;
import com.ensam.gestionabsence.dao.repositories.MatiereRepository;
import com.ensam.gestionabsence.exception.BusinessRuleException;
import com.ensam.gestionabsence.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MatiereManager implements MatiereService {

    @Autowired
    private MatiereRepository matiereRepository;
    @Autowired
    private AffectationRepository affectationRepository;

    @Override
    public List<Matiere> lister() {
        return matiereRepository.findAll();
    }

    @Override
    public Page<Matiere> rechercher(String keyword, int page, int taille) {
        return matiereRepository.rechercher(keyword, PageRequest.of(page, taille));
    }

    @Override
    public Matiere trouver(Long id) {
        return matiereRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Matière introuvable : " + id));
    }

    @Override
    @Transactional
    public void enregistrer(Matiere m) {
        matiereRepository.save(m);
    }

    @Override
    @Transactional
    public void supprimer(Long id) {
        Matiere matiere = trouver(id);
        // une matière utilisée par une affectation ne peut pas être supprimée
        if (affectationRepository.existsByMatiereId(id)) {
            throw new BusinessRuleException("Cette matière est utilisée par une affectation.");
        }
        matiereRepository.delete(matiere);
    }
}
