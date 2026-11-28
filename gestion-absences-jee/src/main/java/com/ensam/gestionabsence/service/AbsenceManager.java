package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Absence;
import com.ensam.gestionabsence.dao.entities.Etudiant;
import com.ensam.gestionabsence.dao.entities.Justificatif;
import com.ensam.gestionabsence.dao.entities.Seance;
import com.ensam.gestionabsence.dao.enums.StatutJustificatif;
import com.ensam.gestionabsence.dao.repositories.AbsenceRepository;
import com.ensam.gestionabsence.dao.repositories.EtudiantRepository;
import com.ensam.gestionabsence.dao.repositories.JustificatifRepository;
import com.ensam.gestionabsence.dao.repositories.SeanceRepository;
import com.ensam.gestionabsence.exception.AccesRefuseException;
import com.ensam.gestionabsence.exception.BusinessRuleException;
import com.ensam.gestionabsence.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AbsenceManager implements AbsenceService {

    @Autowired
    private AbsenceRepository absenceRepository;
    @Autowired
    private SeanceRepository seanceRepository;
    @Autowired
    private EtudiantRepository etudiantRepository;
    @Autowired
    private JustificatifRepository justificatifRepository;

    @Override
    @Transactional
    public List<Etudiant> etudiantsDeLaSeance(Long seanceId, String email) {
        Seance seance = chargerSeance(seanceId);
        verifierProprietaire(seance, email);
        return etudiantRepository.findByClasseId(seance.getAffectation().getClasse().getId());
    }

    @Override
    public List<Long> idsDejaAbsents(Long seanceId) {
        Seance seance = chargerSeance(seanceId);
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        verifierProprietaire(seance, email);
        List<Absence> absences = absenceRepository.findBySeanceId(seanceId);
        List<Long> ids = new ArrayList<>();
        for (Absence absence : absences) {
            ids.add(absence.getEtudiant().getId());
        }
        return ids;
    }

    @Override
    @Transactional
    public void enregistrer(Long seanceId, List<Long> etudiantIds, String email) {
        Seance seance = chargerSeance(seanceId);
        verifierProprietaire(seance, email);
        List<Long> traites = new ArrayList<>();
        for (Long etudiantId : etudiantIds) {
            // RG07 : un seul enregistrement par étudiant et par séance
            if (traites.contains(etudiantId)
                    || absenceRepository.existsByEtudiantIdAndSeanceId(etudiantId, seanceId)) {
                throw new BusinessRuleException("Cet étudiant est déjà absent pour cette séance.");
            }
            absenceRepository.save(construireAbsence(seance, etudiantId));
            traites.add(etudiantId);
        }
    }

    @Override
    @Transactional
    public void modifier(Long absenceId, Integer duree, String motif, String email) {
        Absence absence = absenceRepository.findById(absenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Absence introuvable : " + absenceId));
        verifierProprietaire(absence.getSeance(), email);
        absence.setDuree(duree);
        absence.setMotif(motif);
        absenceRepository.save(absence);
    }

    @Override
    @Transactional
    public void supprimer(Long absenceId, String email) {
        Absence absence = absenceRepository.findById(absenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Absence introuvable : " + absenceId));
        verifierProprietaire(absence.getSeance(), email);
        absenceRepository.delete(absence);
    }

    @Override
    @Transactional
    public Absence trouver(Long id, String email) {
        Absence absence = absenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Absence introuvable : " + id));
        // RG10 / RG11 : seuls l'étudiant concerné et l'enseignant qui a saisi l'absence y ont accès
        boolean etudiant = absence.getEtudiant().getUtilisateur().getEmail().equals(email);
        boolean enseignant = absence.getEnseignant().getUtilisateur().getEmail().equals(email);
        if (!etudiant && !enseignant) {
            throw new AccesRefuseException("Cette absence ne vous appartient pas.");
        }
        return absence;
    }

    @Override
    public Page<Absence> listerPourEnseignant(String email, Long classeId, Long matiereId,
                                              LocalDate du, LocalDate au, int page, int taille) {
        return absenceRepository.rechercherPourEnseignant(email, classeId, matiereId, du, au,
                PageRequest.of(page, taille));
    }

    @Override
    public Page<Absence> listerPourEtudiant(String email, Long matiereId,
                                            LocalDate du, LocalDate au, int page, int taille) {
        return absenceRepository.rechercherPourEtudiant(email, matiereId, du, au,
                PageRequest.of(page, taille));
    }

    @Override
    public Page<Absence> listerToutes(Long classeId, Long matiereId,
                                      LocalDate du, LocalDate au, int page, int taille) {
        return absenceRepository.rechercherToutes(classeId, matiereId, du, au,
                PageRequest.of(page, taille));
    }

    @Override
    public boolean estJustifiee(Absence a) {
        // RG08 : une absence est justifiée si un de ses justificatifs est accepté
        List<Justificatif> justificatifs = justificatifRepository.findByAbsenceId(a.getId());
        for (Justificatif justificatif : justificatifs) {
            if (justificatif.getStatut() == StatutJustificatif.ACCEPTE) {
                return true;
            }
        }
        return false;
    }

    private Seance chargerSeance(Long seanceId) {
        return seanceRepository.findById(seanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Séance introuvable : " + seanceId));
    }

    private void verifierProprietaire(Seance seance, String email) {
        // RG11 : un enseignant ne gère que les absences de ses propres séances
        if (!seance.getAffectation().getEnseignant().getUtilisateur().getEmail().equals(email)) {
            throw new AccesRefuseException("Cette séance n'appartient pas à cet enseignant.");
        }
    }

    private Absence construireAbsence(Seance seance, Long etudiantId) {
        Etudiant etudiant = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant introuvable : " + etudiantId));
        // RG06 : l'étudiant doit appartenir à la classe de la séance
        if (!etudiant.getClasse().getId().equals(seance.getAffectation().getClasse().getId())) {
            throw new BusinessRuleException("Cet étudiant n'appartient pas à la classe de la séance.");
        }
        Absence absence = new Absence();
        absence.setEtudiant(etudiant);
        absence.setSeance(seance);
        absence.setEnseignant(seance.getAffectation().getEnseignant());
        absence.setDateEnregistrement(LocalDateTime.now());
        absence.setDuree((int) Duration.between(seance.getHeureDebut(), seance.getHeureFin()).toMinutes());
        return absence;
    }
}
