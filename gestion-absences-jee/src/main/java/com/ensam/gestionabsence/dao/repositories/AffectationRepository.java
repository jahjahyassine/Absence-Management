package com.ensam.gestionabsence.dao.repositories;

import com.ensam.gestionabsence.dao.entities.Affectation;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

@Transactional
public interface AffectationRepository extends JpaRepository<Affectation, Long> {

    List<Affectation> findByEnseignantUtilisateurEmail(String email);

    boolean existsByEnseignantIdAndClasseIdAndMatiereId(Long enseignantId, Long classeId, Long matiereId);

    boolean existsByEnseignantId(Long enseignantId);

    boolean existsByClasseId(Long classeId);

    boolean existsByMatiereId(Long matiereId);
}
