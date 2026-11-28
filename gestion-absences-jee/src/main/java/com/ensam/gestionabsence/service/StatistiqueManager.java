package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Absence;
import com.ensam.gestionabsence.dao.entities.Etudiant;
import com.ensam.gestionabsence.dao.entities.Seance;
import com.ensam.gestionabsence.dao.repositories.AbsenceRepository;
import com.ensam.gestionabsence.dao.repositories.EtudiantRepository;
import com.ensam.gestionabsence.dao.repositories.SeanceRepository;
import com.ensam.gestionabsence.dto.StatistiqueEnseignantDto;
import com.ensam.gestionabsence.dto.StatistiqueEtudiantDto;
import com.ensam.gestionabsence.dto.StatistiqueGlobaleDto;
import com.ensam.gestionabsence.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatistiqueManager implements StatistiqueService {

    private static final int SEUIL_TAUX_ELEVE = 5;

    @Autowired
    private AbsenceRepository absenceRepository;
    @Autowired
    private SeanceRepository seanceRepository;
    @Autowired
    private EtudiantRepository etudiantRepository;
    @Autowired
    private AbsenceService absenceManager;

    @Override
    @Transactional
    public StatistiqueEtudiantDto pourEtudiant(String email) {
        Etudiant etudiant = etudiantRepository.findByUtilisateurEmail(email);
        if (etudiant == null) {
            throw new ResourceNotFoundException("Étudiant introuvable : " + email);
        }
        List<Absence> absences = absenceRepository.findByEtudiantId(etudiant.getId());
        StatistiqueEtudiantDto dto = new StatistiqueEtudiantDto();
        int minutes = 0;
        int justifiees = 0;
        for (Absence absence : absences) {
            if (absence.getDuree() != null) {
                minutes += absence.getDuree();
            }
            if (absenceManager.estJustifiee(absence)) {
                justifiees++;
            }
        }
        dto.setTotal(absences.size());
        dto.setHeures(minutes / 60.0);
        dto.setJustifiees(justifiees);
        dto.setNonJustifiees(absences.size() - justifiees);
        return dto;
    }

    @Override
    @Transactional
    public StatistiqueEnseignantDto pourEnseignant(String email) {
        List<Seance> seances = seanceRepository
                .findByAffectationEnseignantUtilisateurEmailOrderByDateSeanceDescHeureDebutDesc(email);
        StatistiqueEnseignantDto dto = new StatistiqueEnseignantDto();
        Map<String, Long> absencesParClasse = new LinkedHashMap<>();
        Map<String, Long> parEtudiant = new LinkedHashMap<>();
        long total = 0;
        for (Seance seance : seances) {
            String classe = seance.getAffectation().getClasse().getNom();
            List<Absence> absences = absenceRepository.findBySeanceId(seance.getId());
            total += absences.size();
            absencesParClasse.merge(classe, (long) absences.size(), Long::sum);
            for (Absence absence : absences) {
                parEtudiant.merge(nomEtudiant(absence), 1L, Long::sum);
            }
        }
        dto.setTotal(total);
        dto.setAbsencesParClasse(absencesParClasse);
        dto.setTopEtudiants(extraireTop(parEtudiant, 5));
        return dto;
    }

    @Override
    @Transactional
    public StatistiqueGlobaleDto globales() {
        List<Absence> absences = absenceRepository.findAll();
        StatistiqueGlobaleDto dto = new StatistiqueGlobaleDto();
        Map<String, Long> parClasse = new LinkedHashMap<>();
        Map<String, Long> parMatiere = new LinkedHashMap<>();
        Map<String, Long> parEtudiant = new LinkedHashMap<>();
        long justifiees = 0;
        long nonJustifiees = 0;
        for (Absence absence : absences) {
            parClasse.merge(absence.getSeance().getAffectation().getClasse().getNom(), 1L, Long::sum);
            parMatiere.merge(absence.getSeance().getAffectation().getMatiere().getNom(), 1L, Long::sum);
            if (absenceManager.estJustifiee(absence)) {
                justifiees++;
            } else {
                nonJustifiees++;
                parEtudiant.merge(nomEtudiant(absence), 1L, Long::sum);
            }
        }
        dto.setNbEtudiants(etudiantRepository.count());
        dto.setNbAbsences(absences.size());
        dto.setJustifiees(justifiees);
        dto.setNonJustifiees(nonJustifiees);
        dto.setParClasse(parClasse);
        dto.setParMatiere(parMatiere);
        dto.setEtudiantsTauxEleve(filtrerTauxEleve(parEtudiant));
        return dto;
    }

    private String nomEtudiant(Absence absence) {
        return absence.getEtudiant().getUtilisateur().getNom() + " "
                + absence.getEtudiant().getUtilisateur().getPrenom();
    }

    private Map<String, Long> extraireTop(Map<String, Long> comptes, int limite) {
        List<Map.Entry<String, Long>> entrees = new ArrayList<>(comptes.entrySet());
        entrees.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));
        Map<String, Long> top = new LinkedHashMap<>();
        for (int i = 0; i < entrees.size() && i < limite; i++) {
            top.put(entrees.get(i).getKey(), entrees.get(i).getValue());
        }
        return top;
    }

    private Map<String, Long> filtrerTauxEleve(Map<String, Long> parEtudiant) {
        Map<String, Long> tauxEleve = new LinkedHashMap<>();
        for (Map.Entry<String, Long> entree : parEtudiant.entrySet()) {
            // RG12 : taux élevé = 5 absences non justifiées ou plus
            if (entree.getValue() >= SEUIL_TAUX_ELEVE) {
                tauxEleve.put(entree.getKey(), entree.getValue());
            }
        }
        return tauxEleve;
    }
}
