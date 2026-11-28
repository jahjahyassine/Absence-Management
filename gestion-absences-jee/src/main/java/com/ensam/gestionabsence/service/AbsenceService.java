package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Absence;
import com.ensam.gestionabsence.dao.entities.Etudiant;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface AbsenceService {

    List<Etudiant> etudiantsDeLaSeance(Long seanceId, String email);

    List<Long> idsDejaAbsents(Long seanceId);

    void enregistrer(Long seanceId, List<Long> etudiantIds, String email);

    void modifier(Long absenceId, Integer duree, String motif, String email);

    void supprimer(Long absenceId, String email);

    Absence trouver(Long id, String email);

    Page<Absence> listerPourEnseignant(String email, Long classeId, Long matiereId,
                                       LocalDate du, LocalDate au, int page, int taille);

    Page<Absence> listerPourEtudiant(String email, Long matiereId,
                                     LocalDate du, LocalDate au, int page, int taille);

    Page<Absence> listerToutes(Long classeId, Long matiereId,
                               LocalDate du, LocalDate au, int page, int taille);

    boolean estJustifiee(Absence a);
}
