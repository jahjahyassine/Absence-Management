package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Affectation;
import com.ensam.gestionabsence.dao.entities.Classe;
import com.ensam.gestionabsence.dao.entities.Enseignant;
import com.ensam.gestionabsence.dao.entities.Matiere;
import com.ensam.gestionabsence.dao.repositories.AffectationRepository;
import com.ensam.gestionabsence.dao.repositories.ClasseRepository;
import com.ensam.gestionabsence.dao.repositories.EnseignantRepository;
import com.ensam.gestionabsence.dao.repositories.MatiereRepository;
import com.ensam.gestionabsence.dao.repositories.SeanceRepository;
import com.ensam.gestionabsence.exception.BusinessRuleException;
import com.ensam.gestionabsence.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AffectationManager implements AffectationService {

    @Autowired
    private AffectationRepository affectationRepository;
    @Autowired
    private EnseignantRepository enseignantRepository;
    @Autowired
    private ClasseRepository classeRepository;
    @Autowired
    private MatiereRepository matiereRepository;
    @Autowired
    private SeanceRepository seanceRepository;

    @Override
    public List<Affectation> lister() {
        return affectationRepository.findAll();
    }

    @Override
    public List<Affectation> listerPourEnseignant(String email) {
        return affectationRepository.findByEnseignantUtilisateurEmail(email);
    }

    @Override
    @Transactional
    public void creer(Long enseignantId, Long classeId, Long matiereId) {
        Enseignant enseignant = enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant introuvable : " + enseignantId));
        Classe classe = classeRepository.findById(classeId)
                .orElseThrow(() -> new ResourceNotFoundException("Classe introuvable : " + classeId));
        Matiere matiere = matiereRepository.findById(matiereId)
                .orElseThrow(() -> new ResourceNotFoundException("Matière introuvable : " + matiereId));
        // une seule affectation par triplet enseignant / classe / matière
        if (affectationRepository.existsByEnseignantIdAndClasseIdAndMatiereId(enseignantId, classeId, matiereId)) {
            throw new BusinessRuleException("Cette affectation existe déjà.");
        }
        Affectation affectation = new Affectation();
        affectation.setEnseignant(enseignant);
        affectation.setClasse(classe);
        affectation.setMatiere(matiere);
        affectationRepository.save(affectation);
    }

    @Override
    @Transactional
    public void supprimer(Long id) {
        Affectation affectation = affectationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Affectation introuvable : " + id));
        // une affectation utilisée par une séance ne peut pas être supprimée
        if (seanceRepository.existsByAffectationId(id)) {
            throw new BusinessRuleException("Cette affectation est utilisée par une séance.");
        }
        affectationRepository.delete(affectation);
    }
}
