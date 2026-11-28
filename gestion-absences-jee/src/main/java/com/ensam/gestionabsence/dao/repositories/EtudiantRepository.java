package com.ensam.gestionabsence.dao.repositories;

import com.ensam.gestionabsence.dao.entities.Etudiant;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Transactional
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    @Query("select e from Etudiant e where " +
            "(lower(e.utilisateur.nom) like lower(concat('%', :keyword, '%')) " +
            "or lower(e.utilisateur.prenom) like lower(concat('%', :keyword, '%')) " +
            "or lower(e.numeroInscription) like lower(concat('%', :keyword, '%'))) " +
            "and (:classeId is null or e.classe.id = :classeId)")
    Page<Etudiant> rechercher(@Param("keyword") String keyword,
                              @Param("classeId") Long classeId,
                              Pageable pageable);

    List<Etudiant> findByClasseId(Long classeId);

    boolean existsByNumeroInscription(String numeroInscription);

    Etudiant findByUtilisateurEmail(String email);

    boolean existsByClasseId(Long classeId);

    boolean existsById(Long id);
}
