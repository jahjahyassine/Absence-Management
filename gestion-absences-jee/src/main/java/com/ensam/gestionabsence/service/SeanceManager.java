package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Affectation;
import com.ensam.gestionabsence.dao.entities.Seance;
import com.ensam.gestionabsence.dao.enums.StatutSeance;
import com.ensam.gestionabsence.dao.repositories.AffectationRepository;
import com.ensam.gestionabsence.dao.repositories.SeanceRepository;
import com.ensam.gestionabsence.dto.SeanceForm;
import com.ensam.gestionabsence.exception.AccesRefuseException;
import com.ensam.gestionabsence.exception.BusinessRuleException;
import com.ensam.gestionabsence.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SeanceManager implements SeanceService {

    @Autowired
    private SeanceRepository seanceRepository;
    @Autowired
    private AffectationRepository affectationRepository;

    @Override
    public List<Seance> listerPourEnseignant(String email) {
        return seanceRepository
                .findByAffectationEnseignantUtilisateurEmailOrderByDateSeanceDescHeureDebutDesc(email);
    }

    @Override
    @Transactional
    public Seance trouverPourEnseignant(Long id, String email) {
        Seance seance = seanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Séance introuvable : " + id));
        // RG11 : un enseignant ne gère que les séances de ses propres affectations
        verifierAffectation(seance.getAffectation(), email);
        return seance;
    }

    @Override
    @Transactional
    public void creer(String email, SeanceForm f) {
        Affectation affectation = affectationRepository.findById(f.getAffectationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Affectation introuvable : " + f.getAffectationId()));
        // RG05 : l'enseignant choisit une affectation qui lui est propre
        verifierAffectation(affectation, email);
        verifierHoraires(f);
        Seance seance = new Seance();
        appliquerFormulaire(seance, f, affectation);
        seanceRepository.save(seance);
    }

    @Override
    @Transactional
    public void modifier(Long id, String email, SeanceForm f) {
        Seance seance = trouverPourEnseignant(id, email);
        Affectation affectation = affectationRepository.findById(f.getAffectationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Affectation introuvable : " + f.getAffectationId()));
        verifierAffectation(affectation, email);
        verifierHoraires(f);
        appliquerFormulaire(seance, f, affectation);
        seanceRepository.save(seance);
    }

    @Override
    @Transactional
    public void annuler(Long id, String email) {
        Seance seance = trouverPourEnseignant(id, email);
        seance.setStatut(StatutSeance.ANNULEE);
        seanceRepository.save(seance);
    }

    private void verifierAffectation(Affectation affectation, String email) {
        if (!affectation.getEnseignant().getUtilisateur().getEmail().equals(email)) {
            throw new AccesRefuseException("Cette affectation n'appartient pas à cet enseignant.");
        }
    }

    private void verifierHoraires(SeanceForm f) {
        // RG04 : l'heure de fin doit être postérieure à l'heure de début
        if (!f.getHeureFin().isAfter(f.getHeureDebut())) {
            throw new BusinessRuleException("L'heure de fin doit être postérieure à l'heure de début.");
        }
    }

    private void appliquerFormulaire(Seance seance, SeanceForm f, Affectation affectation) {
        seance.setDateSeance(f.getDateSeance());
        seance.setHeureDebut(f.getHeureDebut());
        seance.setHeureFin(f.getHeureFin());
        seance.setSalle(f.getSalle());
        seance.setStatut(f.getStatut());
        seance.setAffectation(affectation);
    }
}
