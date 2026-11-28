package com.ensam.gestionabsence.dao.repositories;

import com.ensam.gestionabsence.dao.entities.Seance;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

@Transactional
public interface SeanceRepository extends JpaRepository<Seance, Long> {

    List<Seance> findByAffectationEnseignantUtilisateurEmailOrderByDateSeanceDescHeureDebutDesc(String email);

    List<Seance> findByAffectationId(Long affectationId);

    boolean existsByAffectationId(Long affectationId);
}
