package com.ensam.gestionabsence.dao.repositories;

import com.ensam.gestionabsence.dao.entities.Absence;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

@Transactional
public interface AbsenceRepository extends JpaRepository<Absence, Long> {

    // RG07 : un seul enregistrement d'absence par étudiant et par séance
    boolean existsByEtudiantIdAndSeanceId(Long etudiantId, Long seanceId);

    List<Absence> findBySeanceId(Long seanceId);

    List<Absence> findByEtudiantId(Long etudiantId);

    // RG11 : l'enseignant ne voit que les absences de ses propres séances
    @Query("select a from Absence a where a.seance.affectation.enseignant.utilisateur.email = :email " +
            "and (:classeId is null or a.seance.affectation.classe.id = :classeId) " +
            "and (:matiereId is null or a.seance.affectation.matiere.id = :matiereId) " +
            "and (:du is null or a.seance.dateSeance >= :du) " +
            "and (:au is null or a.seance.dateSeance <= :au)")
    Page<Absence> rechercherPourEnseignant(@Param("email") String email,
                                          @Param("classeId") Long classeId,
                                          @Param("matiereId") Long matiereId,
                                          @Param("du") LocalDate du,
                                          @Param("au") LocalDate au,
                                          Pageable pageable);

    // RG10 : l'étudiant ne voit que ses propres absences
    @Query("select a from Absence a where a.etudiant.utilisateur.email = :email " +
            "and (:matiereId is null or a.seance.affectation.matiere.id = :matiereId) " +
            "and (:du is null or a.seance.dateSeance >= :du) " +
            "and (:au is null or a.seance.dateSeance <= :au)")
    Page<Absence> rechercherPourEtudiant(@Param("email") String email,
                                        @Param("matiereId") Long matiereId,
                                        @Param("du") LocalDate du,
                                        @Param("au") LocalDate au,
                                        Pageable pageable);

    @Query("select a from Absence a where " +
            "(:classeId is null or a.seance.affectation.classe.id = :classeId) " +
            "and (:matiereId is null or a.seance.affectation.matiere.id = :matiereId) " +
            "and (:du is null or a.seance.dateSeance >= :du) " +
            "and (:au is null or a.seance.dateSeance <= :au)")
    Page<Absence> rechercherToutes(@Param("classeId") Long classeId,
                                   @Param("matiereId") Long matiereId,
                                   @Param("du") LocalDate du,
                                   @Param("au") LocalDate au,
                                   Pageable pageable);

    long countByEtudiantId(Long etudiantId);

    long countBySeanceAffectationEnseignantId(Long enseignantId);

    long countBySeanceAffectationClasseId(Long classeId);

    long countBySeanceAffectationMatiereId(Long matiereId);
}
