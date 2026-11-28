package com.ensam.gestionabsence.dao.repositories;

import com.ensam.gestionabsence.dao.entities.Enseignant;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Transactional
public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {

    @Query("select e from Enseignant e where " +
            "lower(e.utilisateur.nom) like lower(concat('%', :keyword, '%')) " +
            "or lower(e.utilisateur.prenom) like lower(concat('%', :keyword, '%')) " +
            "or lower(e.matricule) like lower(concat('%', :keyword, '%'))")
    Page<Enseignant> rechercher(@Param("keyword") String keyword, Pageable pageable);

    boolean existsByUtilisateurEmail(String email);

    boolean existsByMatricule(String matricule);

    Enseignant findByUtilisateurEmail(String email);
}
