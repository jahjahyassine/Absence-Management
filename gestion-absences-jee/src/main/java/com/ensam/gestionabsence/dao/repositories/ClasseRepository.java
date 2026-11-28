package com.ensam.gestionabsence.dao.repositories;

import com.ensam.gestionabsence.dao.entities.Classe;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Transactional
public interface ClasseRepository extends JpaRepository<Classe, Long> {

    @Query("select c from Classe c where " +
            "lower(c.nom) like lower(concat('%', :keyword, '%')) " +
            "or lower(c.niveau) like lower(concat('%', :keyword, '%')) " +
            "or lower(c.filiere) like lower(concat('%', :keyword, '%')) " +
            "or lower(c.anneeUniversitaire) like lower(concat('%', :keyword, '%'))")
    Page<Classe> rechercher(@Param("keyword") String keyword, Pageable pageable);

    boolean existsByNomAndAnneeUniversitaire(String nom, String anneeUniversitaire);
}
