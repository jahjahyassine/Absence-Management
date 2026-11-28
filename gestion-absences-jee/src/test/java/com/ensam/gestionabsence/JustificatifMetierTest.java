package com.ensam.gestionabsence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.ensam.gestionabsence.dao.entities.Absence;
import com.ensam.gestionabsence.dao.entities.Affectation;
import com.ensam.gestionabsence.dao.entities.Classe;
import com.ensam.gestionabsence.dao.entities.Enseignant;
import com.ensam.gestionabsence.dao.entities.Etudiant;
import com.ensam.gestionabsence.dao.entities.Matiere;
import com.ensam.gestionabsence.dao.entities.Seance;
import com.ensam.gestionabsence.dao.entities.Utilisateur;
import com.ensam.gestionabsence.dao.enums.Role;
import com.ensam.gestionabsence.dao.enums.StatutSeance;
import com.ensam.gestionabsence.dao.repositories.AbsenceRepository;
import com.ensam.gestionabsence.dao.repositories.AffectationRepository;
import com.ensam.gestionabsence.dao.repositories.ClasseRepository;
import com.ensam.gestionabsence.dao.repositories.EnseignantRepository;
import com.ensam.gestionabsence.dao.repositories.EtudiantRepository;
import com.ensam.gestionabsence.dao.repositories.MatiereRepository;
import com.ensam.gestionabsence.dao.repositories.SeanceRepository;
import com.ensam.gestionabsence.dao.repositories.UtilisateurRepository;
import com.ensam.gestionabsence.dto.JustificatifForm;
import com.ensam.gestionabsence.exception.BusinessRuleException;
import com.ensam.gestionabsence.service.AbsenceService;
import com.ensam.gestionabsence.service.JustificatifService;

@SpringBootTest
@Transactional
public class JustificatifMetierTest {

    private static final byte[] CONTENU = "contenu test".getBytes(StandardCharsets.UTF_8);

    @Autowired
    private AbsenceService absenceService;

    @Autowired
    private JustificatifService justificatifService;

    @Autowired
    private UtilisateurRepository utilisateurRepo;

    @Autowired
    private ClasseRepository classeRepo;

    @Autowired
    private MatiereRepository matiereRepo;

    @Autowired
    private EnseignantRepository enseignantRepo;

    @Autowired
    private EtudiantRepository etudiantRepo;

    @Autowired
    private AffectationRepository affectationRepo;

    @Autowired
    private SeanceRepository seanceRepo;

    @Autowired
    private AbsenceRepository absenceRepo;

    private Utilisateur admin;
    private Utilisateur prof;
    private Utilisateur etudiantUser;
    private Etudiant etudiant;
    private Seance seance;

    @BeforeEach
    void setUp() {
        String motDePasse = new BCryptPasswordEncoder().encode("test123");
        admin = creerUtilisateur("Admin", "Test", "admin@test.ma", motDePasse, Role.ADMIN);
        prof = creerUtilisateur("Martin", "Pierre", "prof@test.ma", motDePasse, Role.ENSEIGNANT);
        etudiantUser = creerUtilisateur("Alami", "Sara", "etudiant@test.ma", motDePasse, Role.ETUDIANT);

        Classe classe = new Classe();
        classe.setNom("GI3");
        classe.setNiveau("3");
        classe.setFiliere("Genie Informatique");
        classe.setAnneeUniversitaire("2026-2027");
        classeRepo.save(classe);

        Matiere matiere = new Matiere();
        matiere.setCode("JST");
        matiere.setNom("Java EE");
        matiere.setDescription("Test des justificatifs");
        matiere.setVolumeHoraire(60);
        matiereRepo.save(matiere);

        Enseignant enseignant = new Enseignant();
        enseignant.setMatricule("ENS-JUST");
        enseignant.setSpecialite("Java EE");
        enseignant.setUtilisateur(prof);
        enseignantRepo.save(enseignant);

        etudiant = new Etudiant();
        etudiant.setNumeroInscription("ETU-JUST");
        etudiant.setDateInscription(LocalDate.of(2026, 9, 1));
        etudiant.setUtilisateur(etudiantUser);
        etudiant.setClasse(classe);
        etudiantRepo.save(etudiant);

        Affectation affectation = new Affectation();
        affectation.setEnseignant(enseignant);
        affectation.setClasse(classe);
        affectation.setMatiere(matiere);
        affectationRepo.save(affectation);

        seance = new Seance();
        seance.setDateSeance(LocalDate.now());
        seance.setHeureDebut(LocalTime.of(8, 0));
        seance.setHeureFin(LocalTime.of(10, 0));
        seance.setSalle("Salle 1");
        seance.setStatut(StatutSeance.PROGRAMMEE);
        seance.setAffectation(affectation);
        seanceRepo.save(seance);
    }

    @Test
    void rg07_absenceDejaEnregistree_jetteBusinessRuleException() {
        Long absenceId = enregistrerAbsence();
        assertEquals(etudiant.getId(), absenceService.trouver(absenceId, prof.getEmail()).getEtudiant().getId());

        assertThrows(BusinessRuleException.class,
                () -> absenceService.enregistrer(seance.getId(), List.of(etudiant.getId()), prof.getEmail()));
    }

    @Test
    void rg09_traitementAccepté_justifieAbsenceEtBloqueNouveauTraitement() {
        Long absenceId = enregistrerAbsence();
        Absence absence = absenceService.trouver(absenceId, etudiantUser.getEmail());
        assertTrue(!absenceService.estJustifiee(absence));

        justificatifService.soumettre(etudiantUser.getEmail(), formulaire(absenceId, "justificatif.pdf"));
        Long justificatifId = justificatifService.listerPourEtudiant(etudiantUser.getEmail()).get(0).getId();
        justificatifService.traiter(justificatifId, true, "ok", admin.getEmail());
        assertTrue(absenceService.estJustifiee(absenceService.trouver(absenceId, etudiantUser.getEmail())));

        assertThrows(BusinessRuleException.class,
                () -> justificatifService.traiter(justificatifId, true, "ok", admin.getEmail()));
    }

    @Test
    void justificatifDejaActif_soumissionSupplémentaire_jetteBusinessRuleException() {
        Long absenceId = enregistrerAbsence();
        justificatifService.soumettre(etudiantUser.getEmail(), formulaire(absenceId, "justificatif.pdf"));

        assertThrows(BusinessRuleException.class,
                () -> justificatifService.soumettre(etudiantUser.getEmail(), formulaire(absenceId, "autre.pdf")));
    }

    @Test
    void fichierTxt_soumission_jetteBusinessRuleException() {
        Long absenceId = enregistrerAbsence();

        assertThrows(BusinessRuleException.class,
                () -> justificatifService.soumettre(etudiantUser.getEmail(), formulaire(absenceId, "justificatif.txt")));
    }

    private Utilisateur creerUtilisateur(String nom, String prenom, String email, String motDePasse, Role role) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(nom);
        utilisateur.setPrenom(prenom);
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(motDePasse);
        utilisateur.setRole(role);
        utilisateur.setActif(true);
        return utilisateurRepo.save(utilisateur);
    }

    private Long enregistrerAbsence() {
        absenceService.enregistrer(seance.getId(), List.of(etudiant.getId()), prof.getEmail());
        return absenceRepo.findBySeanceId(seance.getId()).get(0).getId();
    }

    private JustificatifForm formulaire(Long absenceId, String nomFichier) {
        JustificatifForm form = new JustificatifForm();
        form.setAbsenceId(absenceId);
        form.setMotif("Maladie");
        form.setFichier(new MockMultipartFile("fichier", nomFichier, "application/octet-stream", CONTENU));
        return form;
    }
}
