package com.ensam.gestionabsence;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.ensam.gestionabsence.dao.entities.Classe;
import com.ensam.gestionabsence.dao.entities.Etudiant;
import com.ensam.gestionabsence.dao.entities.Utilisateur;
import com.ensam.gestionabsence.dao.enums.Role;
import com.ensam.gestionabsence.exception.BusinessRuleException;
import com.ensam.gestionabsence.exception.ResourceNotFoundException;
import com.ensam.gestionabsence.service.ClasseService;
import com.ensam.gestionabsence.service.EtudiantService;
import com.ensam.gestionabsence.dao.repositories.ClasseRepository;
import com.ensam.gestionabsence.dao.repositories.EtudiantRepository;
import com.ensam.gestionabsence.dao.repositories.UtilisateurRepository;
import com.ensam.gestionabsence.dto.EtudiantForm;

@SpringBootTest
@Transactional
public class ReglesMetierTest {

    @Autowired
    private EtudiantService etudiantService;

    @Autowired
    private ClasseService classeService;

    @Autowired
    private ClasseRepository classeRepo;

    @Autowired
    private EtudiantRepository etudiantRepo;

    @Autowired
    private UtilisateurRepository utilisateurRepo;

    private Classe classe;

    @BeforeEach
    void setUp() {
        classe = new Classe();
        classe.setNom("GI3");
        classe.setNiveau("3");
        classe.setFiliere("Genie Informatique");
        classe.setAnneeUniversitaire("2026-2027");
        classeRepo.save(classe);
    }

    @AfterEach
    void tearDown() {
        etudiantRepo.deleteAll();
        utilisateurRepo.deleteAll();
        classeRepo.deleteAll();
    }

    @Test
    void rg01_emailExistant_jetteBusinessRuleException() {
        // RG01 : email doit être unique
        Utilisateur util = new Utilisateur();
        util.setNom("Dupont");
        util.setPrenom("Jean");
        util.setEmail("existent@ensam.ma");
        util.setRole(Role.ETUDIANT);
        util.setMotDePasse("$2a$10$");
        util.setActif(true);
        utilisateurRepo.save(util);

        Etudiant etudiant = new Etudiant();
        etudiant.setNumeroInscription("ETU001");
        etudiant.setDateInscription(java.time.LocalDate.of(2026, 9, 1));
        etudiant.setUtilisateur(util);
        etudiant.setClasse(classe);
        etudiantRepo.save(etudiant);

        EtudiantForm form = new EtudiantForm();
        form.setNom("Dupont");
        form.setPrenom("Jean");
        form.setEmail("existent@ensam.ma");
        form.setNumeroInscription("ETU002");
        form.setDateInscription(java.time.LocalDate.of(2026, 9, 1));
        form.setClasseId(classe.getId());

        assertThrows(BusinessRuleException.class, () -> etudiantService.creer(form));
    }

    @Test
    void rg03_classeInexistante_jetteResourceNotFoundException() {
        // RG03 : la classe doit exister - use a fresh email not previously in DB
        // The form uses a DIFFERENT email so the service checks classe existence first
        Utilisateur util = new Utilisateur();
        util.setNom("Test");
        util.setPrenom("User");
        util.setEmail("alpha@ensam.ma");
        util.setRole(Role.ETUDIANT);
        util.setMotDePasse("$2a$10$");
        util.setActif(true);
        utilisateurRepo.save(util);

        Etudiant etudiant = new Etudiant();
        etudiant.setNumeroInscription("ETU001");
        etudiant.setDateInscription(java.time.LocalDate.of(2026, 9, 1));
        etudiant.setUtilisateur(util);
        etudiant.setClasse(classe);
        etudiantRepo.save(etudiant);

        // Use a DIFFERENT email and different numeroInscription for the form
        // so the service checks classe existence first
        EtudiantForm form = new EtudiantForm();
        form.setNom("Dupont");
        form.setPrenom("Jean");
        form.setEmail("beta@ensam.ma");
        form.setNumeroInscription("ETU003");
        form.setDateInscription(java.time.LocalDate.of(2026, 9, 1));
        form.setClasseId(999L);

        assertThrows(ResourceNotFoundException.class, () -> etudiantService.creer(form));
    }

    @Test
    void rg11_classeSupprimeeUtilisee_jetteBusinessRuleException() {
        Utilisateur util = new Utilisateur();
        util.setNom("Sara");
        util.setPrenom("Alami");
        util.setEmail("sara@ensam.ma");
        util.setRole(Role.ETUDIANT);
        util.setMotDePasse("$2a$10$");
        util.setActif(true);
        utilisateurRepo.save(util);

        Etudiant etudiant = new Etudiant();
        etudiant.setNumeroInscription("ETU002");
        etudiant.setDateInscription(java.time.LocalDate.of(2026, 9, 1));
        etudiant.setUtilisateur(util);
        etudiant.setClasse(classe);
        etudiantRepo.save(etudiant);

        assertThrows(BusinessRuleException.class, () -> classeService.supprimer(classe.getId()));
    }
}