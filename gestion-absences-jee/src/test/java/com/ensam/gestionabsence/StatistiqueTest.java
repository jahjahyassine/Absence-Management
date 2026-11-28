package com.ensam.gestionabsence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.ensam.gestionabsence.dao.entities.Absence;
import com.ensam.gestionabsence.dao.entities.Classe;
import com.ensam.gestionabsence.dao.entities.Etudiant;
import com.ensam.gestionabsence.dao.entities.Matiere;
import com.ensam.gestionabsence.dao.entities.Seance;
import com.ensam.gestionabsence.dao.entities.Affectation;
import com.ensam.gestionabsence.dao.entities.Enseignant;
import com.ensam.gestionabsence.dao.entities.Utilisateur;
import com.ensam.gestionabsence.dao.enums.Role;
import com.ensam.gestionabsence.dao.repositories.AbsenceRepository;
import com.ensam.gestionabsence.dao.repositories.AffectationRepository;
import com.ensam.gestionabsence.dao.repositories.ClasseRepository;
import com.ensam.gestionabsence.dao.repositories.EtudiantRepository;
import com.ensam.gestionabsence.dao.repositories.MatiereRepository;
import com.ensam.gestionabsence.dao.repositories.SeanceRepository;
import com.ensam.gestionabsence.dao.repositories.UtilisateurRepository;
import com.ensam.gestionabsence.dao.repositories.EnseignantRepository;
import com.ensam.gestionabsence.dto.StatistiqueEtudiantDto;
import com.ensam.gestionabsence.dto.StatistiqueGlobaleDto;
import com.ensam.gestionabsence.service.StatistiqueService;

@SpringBootTest
@Transactional
public class StatistiqueTest {

    @Autowired
    private StatistiqueService statistiqueService;

    @Autowired
    private EtudiantRepository etudiantRepo;

    @Autowired
    private AbsenceRepository absenceRepo;

    @Autowired
    private SeanceRepository seanceRepo;

    @Autowired
    private UtilisateurRepository utilisateurRepo;

    @Autowired
    private ClasseRepository classeRepo;

    @Autowired
    private MatiereRepository matiereRepo;

    @Autowired
    private EnseignantRepository enseignantRepo;

    @Autowired
    private AffectationRepository affectationRepo;

    private Utilisateur etudiant;
    private Classe classe;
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
        matiere.setCode("MAT" + System.currentTimeMillis() % 1000);
        matiere.setNom("Mathématiques");
        matiereRepo.save(matiere);

        Utilisateur util = new Utilisateur();
        util.setNom("Martin");
        util.setPrenom("Pierre");
        util.setEmail("martin" + System.currentTimeMillis() % 10000 + "@ensam.ma");
        util.setRole(Role.ENSEIGNANT);
        util.setMotDePasse("$2a$10$");
        util.setActif(true);
        utilisateurRepo.save(util);

        Enseignant ens = new Enseignant();
        ens.setMatricule("ENS" + System.currentTimeMillis() % 1000);
        ens.setSpecialite("Mathématiques");
        ens.setUtilisateur(util);
        enseignantRepo.save(ens);

        Affectation aff = new Affectation();
        aff.setClasse(classe);
        aff.setMatiere(matiere);
        aff.setEnseignant(ens);
        affectationRepo.save(aff);

        etudiant = new Utilisateur();
        etudiant.setNom("Dupont");
        etudiant.setPrenom("Jean");
        etudiant.setEmail("dupont" + System.currentTimeMillis() % 10000 + "@ensam.ma");
        etudiant.setRole(Role.ETUDIANT);
        etudiant.setMotDePasse("$2a$10$");
        etudiant.setActif(true);
        utilisateurRepo.save(etudiant);

        Etudiant e = new Etudiant();
        e.setNumeroInscription("ETU001");
        e.setDateInscription(java.time.LocalDate.of(2026, 9, 1));
        e.setUtilisateur(etudiant);
        e.setClasse(classe);
        etudiantRepo.save(e);

        // Create 7 absences for RG12 testing (5+ = taux élevé)
        for (int i = 0; i < 7; i++) {
            Seance s = new Seance();
            s.setDateSeance(java.time.LocalDate.now().minusDays(i));
            s.setHeureDebut(java.time.LocalTime.of(8, 0));
            s.setHeureFin(java.time.LocalTime.of(10, 0));
            s.setSalle("Salle 1");
            s.setAffectation(aff);
            s.setStatut(com.ensam.gestionabsence.dao.enums.StatutSeance.PROGRAMMEE);
            seanceRepo.save(s);

            Absence a = new Absence();
            a.setSeance(s);
            a.setEtudiant(e);
            a.setDuree(60);
            a.setMotif("Motif " + i);
            a.setDateEnregistrement(java.time.LocalDateTime.now());
            a.setEnseignant(ens);
            absenceRepo.save(a);
        }
    }

    @Test
    void rg12_totalComputeNotStored_etudiantDto() {
        // RG12 : le total est calculé, pas stocké
        StatistiqueEtudiantDto dto = statistiqueService.pourEtudiant(etudiant.getEmail());
        assertNotNull(dto);
        assertEquals(7, dto.getTotal());
        // 7 * 60 min = 420 min = 7.0 heures
        assertEquals(7.0, dto.getHeures(), 0.1);
        assertEquals(7, dto.getNonJustifiees());
        assertEquals(0, dto.getJustifiees());
    }

    @Test
    void rg12_totalComputeNotStored_globales() {
        // RG12 : le total est calculé, pas stocké (niveau global)
        StatistiqueGlobaleDto dto = statistiqueService.globales();
        assertNotNull(dto);
        assert (dto.getNbAbsences() > 0);
        // Vérifier la cohérence : justifiées + non justifiées = total
        assert (dto.getJustifiees() + dto.getNonJustifiees() == dto.getNbAbsences());
    }
}