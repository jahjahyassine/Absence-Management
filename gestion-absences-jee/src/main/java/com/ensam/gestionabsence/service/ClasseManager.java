package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Classe;
import com.ensam.gestionabsence.dao.repositories.AffectationRepository;
import com.ensam.gestionabsence.dao.repositories.ClasseRepository;
import com.ensam.gestionabsence.dao.repositories.EtudiantRepository;
import com.ensam.gestionabsence.exception.BusinessRuleException;
import com.ensam.gestionabsence.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClasseManager implements ClasseService {

    @Autowired
    private ClasseRepository classeRepository;
    @Autowired
    private EtudiantRepository etudiantRepository;
    @Autowired
    private AffectationRepository affectationRepository;

    @Override
    public List<Classe> lister() {
        return classeRepository.findAll();
    }

    @Override
    public Page<Classe> rechercher(String keyword, int page, int taille) {
        return classeRepository.rechercher(keyword, PageRequest.of(page, taille));
    }

    @Override
    public Classe trouver(Long id) {
        return classeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Classe introuvable : " + id));
    }

    @Override
    @Transactional
    public void enregistrer(Classe c) {
        classeRepository.save(c);
    }

    @Override
    @Transactional
    public void supprimer(Long id) {
        Classe classe = trouver(id);
        // RG03 : une classe utilisée par un étudiant ou une affectation ne peut pas être supprimée
        if (etudiantRepository.existsByClasseId(id) || affectationRepository.existsByClasseId(id)) {
            throw new BusinessRuleException("Cette classe est utilisée par un étudiant ou une affectation.");
        }
        classeRepository.delete(classe);
    }
}
