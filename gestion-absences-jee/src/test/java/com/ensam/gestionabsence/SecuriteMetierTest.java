package com.ensam.gestionabsence;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.ensam.gestionabsence.dao.entities.Affectation;
import com.ensam.gestionabsence.dao.entities.Classe;
import com.ensam.gestionabsence.dao.entities.Enseignant;
import com.ensam.gestionabsence.dao.entities.Matiere;
import com.ensam.gestionabsence.dao.entities.Seance;
import com.ensam.gestionabsence.dao.entities.Utilisateur;
import com.ensam.gestionabsence.dao.enums.Role;
import com.ensam.gestionabsence.dao.enums.StatutSeance;
import com.ensam.gestionabsence.exception.AccesRefuseException;
import com.ensam.gestionabsence.exception.BusinessRuleException;
import com.ensam.gestionabsence.dao.repositories.AffectationRepository;
import com.ensam.gestionabsence.dao.repositories.ClasseRepository;
import com.ensam.gestionabsence.dao.repositories.EnseignantRepository;
import com.ensam.gestionabsence.dao.repositories.MatiereRepository;
import com.ensam.gestionabsence.dao.repositories.SeanceRepository;
import com.ensam.gestionabsence.dao.repositories.UtilisateurRepository;
import com.ensam.gestionabsence.service.SeanceService;
import com.ensam.gestionabsence.dto.SeanceForm;

@SpringBootTest
@Transactional
public class SecuriteMetierTest {

    @Autowired
    private SeanceService seanceService;

    @Autowired
    private AffectationRepository affectationRepo;

    @Autowired
    private EnseignantRepository enseignantRepo;

    @Autowired
    private MatiereRepository matiereRepo;

    @Autowired
    private SeanceRepository seanceRepo;

    @Autowired
    private UtilisateurRepository utilisateurRepo;

    @Autowired
    private ClasseRepository classeRepo;

    private Classe classe;
    private Utilisateur util1;
    private Utilisateur util2;
    private Enseignant ens1;
    private Enseignant ens2;
    private Matiere matiere;

    @BeforeEach
    void setUp() {
        classe = new Classe();
        classe.setNom("GI3");
        classe.setNiveau("3");
        classe.setFiliere("Genie Informatique");
        classe.setAnneeUniversitaire("2026-2027");
        classeRepo.save(classe);

        matiere = new Matiere();
        matiere.setCode("MAT001");
        matiere.setNom("Mathématiques");
        matiereRepo.save(matiere);

        util1 = new Utilisateur();
        util1.setNom("Martin");
        util1.setPrenom("Pierre");
        util1.setEmail("martin@ensam.ma");
        util1.setRole(Role.ENSEIGNANT);
        util1.setMotDePasse("$2a$10$");
        util1.setActif(true);
        utilisateurRepo.save(util1);

        ens1 = new Enseignant();
        ens1.setMatricule("MAT001");
        ens1.setSpecialite("Mathématiques");
        ens1.setUtilisateur(util1);
        enseignantRepo.save(ens1);

        util2 = new Utilisateur();
        util2.setNom("Durand");
        util2.setPrenom("Claude");
        util2.setEmail("durand@ensam.ma");
        util2.setRole(Role.ENSEIGNANT);
        util2.setMotDePasse("$2a$10$");
        util2.setActif(true);
        utilisateurRepo.save(util2);

        ens2 = new Enseignant();
        ens2.setMatricule("MAT002");
        ens2.setSpecialite("Physique");
        ens2.setUtilisateur(util2);
        enseignantRepo.save(ens2);
    }

    @Test
    void rg05_enseignantNonAffecteSeance_jetteAccesRefuseException() {
        // RG05 : l'enseignant choisit une affectation qui lui est propre
        Affectation affectation = new Affectation();
        affectation.setEnseignant(ens2);
        affectation.setClasse(classe);
        affectation.setMatiere(matiere);
        affectationRepo.save(affectation);

        Seance formSeance = new Seance();
        formSeance.setDateSeance(java.time.LocalDate.now());
        formSeance.setHeureDebut(java.time.LocalTime.of(8, 0));
        formSeance.setHeureFin(java.time.LocalTime.of(10, 0));
        formSeance.setSalle("Salle 1");
        formSeance.setAffectation(affectation);
        formSeance.setStatut(StatutSeance.PROGRAMMEE);
        seanceRepo.save(formSeance);

        SeanceForm form = new SeanceForm();
        form.setAffectationId(affectation.getId());
        form.setDateSeance(java.time.LocalDate.now());
        form.setHeureDebut(java.time.LocalTime.of(8, 0));
        form.setHeureFin(java.time.LocalTime.of(10, 0));
        form.setSalle("Salle 1");
        form.setStatut(StatutSeance.PROGRAMMEE);

        assertThrows(AccesRefuseException.class, () -> seanceService.creer(util1.getEmail(), form));
    }
}