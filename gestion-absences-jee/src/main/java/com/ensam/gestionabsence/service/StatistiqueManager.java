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

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatistiqueManager implements StatistiqueService {

    private static final int SEUIL_TAUX_ELEVE = 5;
    private static final DateTimeFormatter FORMATTEUR_PERIODE = DateTimeFormatter.ofPattern("yyyy-MM");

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
        remplirStatistiques(dto, seances);
        return dto;
    }

    @Override
    @Transactional
    public StatistiqueGlobaleDto globales() {
        List<Absence> absences = absenceRepository.findAll();
        Map<String, Long> parClasse = new LinkedHashMap<>();
        Map<String, Long> parMatiere = new LinkedHashMap<>();
        Map<String, Long> parEtudiant = new LinkedHashMap<>();
        long justifiees = accumuler(absences, parClasse, parMatiere, parEtudiant);
        StatistiqueGlobaleDto dto = new StatistiqueGlobaleDto();
        dto.setNbEtudiants(etudiantRepository.count());
        dto.setNbAbsences(absences.size());
        dto.setJustifiees(justifiees);
        dto.setNonJustifiees(absences.size() - justifiees);
        dto.setParClasse(parClasse);
        dto.setParMatiere(parMatiere);
        dto.setEtudiantsTauxEleve(filtrerTauxEleve(parEtudiant));
        return dto;
    }

    private void remplirStatistiques(StatistiqueEnseignantDto dto, List<Seance> seances) {
        Map<String, Long> parClasse = new LinkedHashMap<>();
        Map<String, Long> parMatiere = new LinkedHashMap<>();
        Map<String, Long> parPeriode = new LinkedHashMap<>();
        Map<String, Long> parEtudiant = new LinkedHashMap<>();
        long total = 0;
        for (Seance seance : seances) {
            List<Absence> absences = absenceRepository.findBySeanceId(seance.getId());
            total += absences.size();
            parClasse.merge(seance.getAffectation().getClasse().getNom(), (long) absences.size(), Long::sum);
            cumuler(absences, seance, parMatiere, parPeriode, parEtudiant);
        }
        dto.setTotal(total);
        dto.setAbsencesParClasse(parClasse);
        dto.setAbsencesParMatiere(parMatiere);
        dto.setAbsencesParPeriode(parPeriode);
        dto.setTopEtudiants(extraireTop(parEtudiant, 5));
    }

    private void cumuler(List<Absence> absences, Seance seance, Map<String, Long> parMatiere,
                         Map<String, Long> parPeriode, Map<String, Long> parEtudiant) {
        String matiere = seance.getAffectation().getMatiere().getNom();
        String periode = seance.getDateSeance().format(FORMATTEUR_PERIODE);
        for (Absence absence : absences) {
            parMatiere.merge(matiere, 1L, Long::sum);
            parPeriode.merge(periode, 1L, Long::sum);
            parEtudiant.merge(nomEtudiant(absence), 1L, Long::sum);
        }
    }

    private long accumuler(List<Absence> absences, Map<String, Long> parClasse,
                           Map<String, Long> parMatiere, Map<String, Long> parEtudiant) {
        long justifiees = 0;
        for (Absence absence : absences) {
            parClasse.merge(absence.getSeance().getAffectation().getClasse().getNom(), 1L, Long::sum);
            parMatiere.merge(absence.getSeance().getAffectation().getMatiere().getNom(), 1L, Long::sum);
            if (absenceManager.estJustifiee(absence)) {
                justifiees++;
            } else {
                parEtudiant.merge(nomEtudiant(absence), 1L, Long::sum);
            }
        }
        return justifiees;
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
