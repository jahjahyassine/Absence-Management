package com.ensam.gestionabsence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.ensam.gestionabsence.dao.entities.Absence;
import com.ensam.gestionabsence.dao.entities.Affectation;
import com.ensam.gestionabsence.dao.entities.Classe;
import com.ensam.gestionabsence.dao.entities.Enseignant;
import com.ensam.gestionabsence.dao.entities.Etudiant;
import com.ensam.gestionabsence.dao.entities.Justificatif;
import com.ensam.gestionabsence.dao.entities.Matiere;
import com.ensam.gestionabsence.dao.entities.Seance;
import com.ensam.gestionabsence.dao.entities.Utilisateur;
import com.ensam.gestionabsence.dao.enums.Role;
import com.ensam.gestionabsence.dao.enums.StatutJustificatif;
import com.ensam.gestionabsence.dao.enums.StatutSeance;
import com.ensam.gestionabsence.dao.repositories.AbsenceRepository;
import com.ensam.gestionabsence.dao.repositories.AffectationRepository;
import com.ensam.gestionabsence.dao.repositories.ClasseRepository;
import com.ensam.gestionabsence.dao.repositories.EnseignantRepository;
import com.ensam.gestionabsence.dao.repositories.EtudiantRepository;
import com.ensam.gestionabsence.dao.repositories.JustificatifRepository;
import com.ensam.gestionabsence.dao.repositories.MatiereRepository;
import com.ensam.gestionabsence.dao.repositories.SeanceRepository;
import com.ensam.gestionabsence.dao.repositories.UtilisateurRepository;
import com.ensam.gestionabsence.dto.SeanceForm;
import com.ensam.gestionabsence.dto.StatistiqueEnseignantDto;
import com.ensam.gestionabsence.dto.StatistiqueEtudiantDto;
import com.ensam.gestionabsence.exception.AccesRefuseException;
import com.ensam.gestionabsence.exception.BusinessRuleException;
import com.ensam.gestionabsence.service.AbsenceService;
import com.ensam.gestionabsence.service.AuthService;
import com.ensam.gestionabsence.service.JustificatifService;
import com.ensam.gestionabsence.service.MatiereService;
import com.ensam.gestionabsence.service.SeanceService;
import com.ensam.gestionabsence.service.StatistiqueService;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class P4F1RegressionTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private AbsenceService absenceService;
    @Autowired
    private AuthService authService;
    @Autowired
    private JustificatifService justificatifService;
    @Autowired
    private MatiereService matiereService;
    @Autowired
    private SeanceService seanceService;
    @Autowired
    private StatistiqueService statistiqueService;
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
    @Autowired
    private JustificatifRepository justificatifRepo;

    private Utilisateur admin;
    private Utilisateur profUser;
    private Utilisateur etudiantUser;
    private Utilisateur horsClasseUser;
    private Classe classe;
    private Classe autreClasse;
    private Matiere matiere;
    private Enseignant prof;
    private Enseignant autreProf;
    private Etudiant etudiant;
    private Etudiant etudiantHorsClasse;
    private Affectation affectationProf;
    private Seance seanceProf;
    private Seance seanceAutre;

    @BeforeEach
    void setUp() {
        creerComptes();
        creerClassesEtMatiere();
        creerPersonnels();
        creerAffectationsEtSeances();
    }

    private void creerComptes() {
        admin = creerUtilisateur("Admin", "Ensam", "admin@ensam.ma", Role.ADMIN, true);
        profUser = creerUtilisateur("Martin", "Pierre", "prof@ensam.ma", Role.ENSEIGNANT, true);
        creerUtilisateur("Durand", "Claude", "autre-prof@ensam.ma", Role.ENSEIGNANT, true);
        etudiantUser = creerUtilisateur("Alami", "Sara", "etudiant@ensam.ma", Role.ETUDIANT, true);
        horsClasseUser = creerUtilisateur("Bennani", "Laila", "hors-classe@ensam.ma", Role.ETUDIANT, true);
        creerUtilisateur("Inactif", "Compte", "inactif@ensam.ma", Role.ETUDIANT, false);
    }

    private Utilisateur creerUtilisateur(String nom, String prenom, String email, Role role, boolean actif) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(nom);
        utilisateur.setPrenom(prenom);
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse("$2a$10$dummyHashPourRegression");
        utilisateur.setRole(role);
        utilisateur.setActif(actif);
        return utilisateurRepo.save(utilisateur);
    }

    private void creerClassesEtMatiere() {
        classe = creerClasse("GI3-P4F1");
        autreClasse = creerClasse("GI4-P4F1");
        matiere = new Matiere();
        matiere.setCode("P4F1-MAT");
        matiere.setNom("Statistique");
        matiere.setVolumeHoraire(60);
        matiereRepo.save(matiere);
    }

    private Classe creerClasse(String nom) {
        Classe classeCreee = new Classe();
        classeCreee.setNom(nom);
        classeCreee.setNiveau("3");
        classeCreee.setFiliere("Genie Informatique");
        classeCreee.setAnneeUniversitaire("2026-2027");
        return classeRepo.save(classeCreee);
    }

    private void creerPersonnels() {
        prof = new Enseignant();
        prof.setMatricule("P4F1-ENS1");
        prof.setSpecialite("Statistique");
        prof.setUtilisateur(profUser);
        enseignantRepo.save(prof);

        Utilisateur autreProfUser = utilisateurRepo.findByEmail("autre-prof@ensam.ma");
        autreProf = new Enseignant();
        autreProf.setMatricule("P4F1-ENS2");
        autreProf.setSpecialite("Statistique");
        autreProf.setUtilisateur(autreProfUser);
        enseignantRepo.save(autreProf);

        etudiant = creerEtudiant("P4F1-ETU1", etudiantUser, classe);
        etudiantHorsClasse = creerEtudiant("P4F1-ETU2", horsClasseUser, autreClasse);
    }

    private Etudiant creerEtudiant(String numero, Utilisateur utilisateur, Classe classeEtudiant) {
        Etudiant etudiantCree = new Etudiant();
        etudiantCree.setNumeroInscription(numero);
        etudiantCree.setDateInscription(LocalDate.of(2026, 9, 1));
        etudiantCree.setUtilisateur(utilisateur);
        etudiantCree.setClasse(classeEtudiant);
        return etudiantRepo.save(etudiantCree);
    }

    private void creerAffectationsEtSeances() {
        affectationProf = creerAffectation(prof);
        Affectation affectationAutre = creerAffectation(autreProf);
        seanceProf = creerSeance(affectationProf);
        seanceAutre = creerSeance(affectationAutre);
    }

    private Affectation creerAffectation(Enseignant enseignant) {
        Affectation affectation = new Affectation();
        affectation.setEnseignant(enseignant);
        affectation.setClasse(classe);
        affectation.setMatiere(matiere);
        return affectationRepo.save(affectation);
    }

    private Seance creerSeance(Affectation affectation) {
        Seance seance = new Seance();
        seance.setDateSeance(LocalDate.now());
        seance.setHeureDebut(LocalTime.of(8, 0));
        seance.setHeureFin(LocalTime.of(10, 0));
        seance.setSalle("Salle 1");
        seance.setStatut(StatutSeance.PROGRAMMEE);
        seance.setAffectation(affectation);
        return seanceRepo.save(seance);
    }

    private Absence creerAbsence(Seance seance, Etudiant etudiantAbsent) {
        Absence absence = new Absence();
        absence.setSeance(seance);
        absence.setEtudiant(etudiantAbsent);
        absence.setEnseignant(seance.getAffectation().getEnseignant());
        absence.setDateEnregistrement(LocalDateTime.now());
        absence.setDuree((int) Duration.between(seance.getHeureDebut(), seance.getHeureFin()).toMinutes());
        absence.setMotif("Maladie");
        return absenceRepo.save(absence);
    }

    private Justificatif creerJustificatif(Absence absence) {
        Justificatif justificatif = new Justificatif();
        justificatif.setAbsence(absence);
        justificatif.setMotif("Certificat médical");
        justificatif.setCheminFichier("p4f1.pdf");
        justificatif.setDateSoumission(LocalDateTime.now());
        justificatif.setStatut(StatutJustificatif.EN_ATTENTE);
        return justificatifRepo.save(justificatif);
    }

    @Test
    @WithMockUser(username = "prof@ensam.ma", roles = "ENSEIGNANT")
    void rg11_seanceAutreEnseignant_jetteAccesRefuseException() {
        assertThrows(AccesRefuseException.class,
                () -> absenceService.idsDejaAbsents(seanceAutre.getId()));
    }

    @Test
    void rg06_etudiantHorsClasse_jetteBusinessRuleException() {
        assertThrows(BusinessRuleException.class,
                () -> absenceService.enregistrer(seanceProf.getId(),
                        List.of(etudiantHorsClasse.getId()), profUser.getEmail()));
    }

    @Test
    void rg09_commentaireTropLong_jetteBusinessRuleException() {
        Justificatif justificatif = creerJustificatif(creerAbsence(seanceProf, etudiant));

        assertThrows(BusinessRuleException.class,
                () -> justificatifService.traiter(justificatif.getId(), true, "x".repeat(256), admin.getEmail()));
    }

    @Test
    void matiereCodeDuplique_jetteBusinessRuleException() {
        Matiere doublon = new Matiere();
        doublon.setCode(matiere.getCode());
        doublon.setNom("Doublon");

        assertThrows(BusinessRuleException.class, () -> matiereService.enregistrer(doublon));
    }

    @Test
    void matiereModificationAvecSonPropreCode_reussit() {
        matiere.setNom("Statistiques appliquées");

        matiereService.enregistrer(matiere);

        assertEquals("Statistiques appliquées", matiereService.trouver(matiere.getId()).getNom());
    }

    @Test
    void statistiquesEnseignant_contiennentMatiereEtPeriode() {
        creerAbsence(seanceProf, etudiant);

        StatistiqueEnseignantDto stats = statistiqueService.pourEnseignant(profUser.getEmail());

        assertFalse(stats.getAbsencesParMatiere().isEmpty());
        assertFalse(stats.getAbsencesParPeriode().isEmpty());
    }

    @Test
    @WithMockUser(username = "etudiant@ensam.ma", roles = "ETUDIANT")
    void pageMesAbsences_contientLesAttributsAttendus() throws Exception {
        creerJustificatif(creerAbsence(seanceProf, etudiant));

        mockMvc.perform(get("/etudiant/mes-absences"))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiant/mes-absences"))
                .andExpect(model().attributeExists("items", "stats", "justifiees", "justificatifsActifs"));
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void postSansCsrf_estRefuse() throws Exception {
        mockMvc.perform(post("/admin/classes/nouveau")
                        .param("nom", "GI5-P4F1")
                        .param("niveau", "5")
                        .param("filiere", "Genie Informatique")
                        .param("anneeUniversitaire", "2026-2027"))
                .andExpect(status().isForbidden());
    }

    @Test
    void compteInactif_loadUserByUsername_jetteUsernameNotFoundException() {
        assertThrows(UsernameNotFoundException.class,
                () -> authService.loadUserByUsername("inactif@ensam.ma"));
    }

    @Test
    void absence120Minutes_compteDeuxHeures() {
        creerAbsence(seanceProf, etudiant);

        StatistiqueEtudiantDto stats = statistiqueService.pourEtudiant(etudiantUser.getEmail());

        assertEquals(1, stats.getTotal());
        assertEquals(2.0, stats.getHeures(), 0.001);
    }

    @Test
    void seanceHeureFinNonPosterieure_jetteBusinessRuleException() {
        assertThrows(BusinessRuleException.class, () -> seanceService.creer(profUser.getEmail(),
                formulaireSeance(LocalTime.of(9, 0))));
        assertThrows(BusinessRuleException.class, () -> seanceService.creer(profUser.getEmail(),
                formulaireSeance(LocalTime.of(10, 0))));
    }

    private SeanceForm formulaireSeance(LocalTime heureFin) {
        SeanceForm form = new SeanceForm();
        form.setAffectationId(affectationProf.getId());
        form.setDateSeance(LocalDate.now());
        form.setHeureDebut(LocalTime.of(10, 0));
        form.setHeureFin(heureFin);
        form.setSalle("Salle 2");
        form.setStatut(StatutSeance.PROGRAMMEE);
        return form;
    }
}
