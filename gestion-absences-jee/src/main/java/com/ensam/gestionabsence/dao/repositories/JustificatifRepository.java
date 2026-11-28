package com.ensam.gestionabsence.dao.repositories;

import com.ensam.gestionabsence.dao.entities.Justificatif;
import com.ensam.gestionabsence.dao.enums.StatutJustificatif;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

@Transactional
public interface JustificatifRepository extends JpaRepository<Justificatif, Long> {

    List<Justificatif> findByAbsenceId(Long absenceId);

    // RG10 : l'étudiant ne voit que ses propres justificatifs
    List<Justificatif> findByAbsenceEtudiantUtilisateurEmail(String email);

    List<Justificatif> findByStatut(StatutJustificatif statut);

    // Un seul justificatif actif (EN_ATTENTE ou ACCEPTE) par absence
    boolean existsByAbsenceIdAndStatutIn(Long absenceId, List<StatutJustificatif> statuts);
}
