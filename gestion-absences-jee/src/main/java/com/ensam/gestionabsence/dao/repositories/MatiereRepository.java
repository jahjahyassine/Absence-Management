package com.ensam.gestionabsence.dao.repositories;

import com.ensam.gestionabsence.dao.entities.Matiere;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Transactional
public interface MatiereRepository extends JpaRepository<Matiere, Long> {

    @Query("select m from Matiere m where " +
            "lower(m.code) like lower(concat('%', :keyword, '%')) " +
            "or lower(m.nom) like lower(concat('%', :keyword, '%'))")
    Page<Matiere> rechercher(@Param("keyword") String keyword, Pageable pageable);

    boolean existsByCode(String code);
}
