package com.ensam.gestionabsence.dao.repositories;

import com.ensam.gestionabsence.dao.entities.Utilisateur;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

@Transactional
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Utilisateur findByEmail(String email);

    boolean existsByEmail(String email);
}
