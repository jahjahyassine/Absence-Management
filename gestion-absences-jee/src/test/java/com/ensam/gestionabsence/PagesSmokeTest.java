package com.ensam.gestionabsence;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.ensam.gestionabsence.dao.enums.Role;
import com.ensam.gestionabsence.dao.enums.StatutJustificatif;
import com.ensam.gestionabsence.dao.enums.StatutSeance;
import com.ensam.gestionabsence.dao.entities.Absence;
import com.ensam.gestionabsence.dao.entities.Affectation;
import com.ensam.gestionabsence.dao.entities.Classe;
import com.ensam.gestionabsence.dao.entities.Enseignant;
import com.ensam.gestionabsence.dao.entities.Etudiant;
import com.ensam.gestionabsence.dao.entities.Justificatif;
import com.ensam.gestionabsence.dao.entities.Matiere;
import com.ensam.gestionabsence.dao.entities.Seance;
import com.ensam.gestionabsence.dao.entities.Utilisateur;
import com.ensam.gestionabsence.dao.repositories.AbsenceRepository;
import com.ensam.gestionabsence.dao.repositories.AffectationRepository;
import com.ensam.gestionabsence.dao.repositories.ClasseRepository;
import com.ensam.gestionabsence.dao.repositories.EnseignantRepository;
import com.ensam.gestionabsence.dao.repositories.EtudiantRepository;
import com.ensam.gestionabsence.dao.repositories.JustificatifRepository;
import com.ensam.gestionabsence.dao.repositories.MatiereRepository;
import com.ensam.gestionabsence.dao.repositories.SeanceRepository;
import com.ensam.gestionabsence.dao.repositories.UtilisateurRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PagesSmokeTest {

    @Autowired
    private MockMvc mockMvc;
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

    private Utilisateur utilProf;
    private Utilisateur utilEtudiant;
    private Classe classe;
    private Matiere matiere;
    private Enseignant enseignant;
    private Etudiant etudiant;
    private Seance seance;
    private Absence absence;
    private Justificatif justificatif;

    @BeforeEach
    void setUp() {
        creerComptes();
        creerClasseEtMatiere();
        creerEnseignantEtEtudiant();
        creerAffectationEtSeance();
        creerAbsenceEtJustificatif();
    }

    private void creerComptes() {
        creerUtilisateur("Admin", "Ensam", "admin@ensam.ma", Role.ADMIN);
        utilProf = creerUtilisateur("Prof", "Enseignant", "prof@ensam.ma", Role.ENSEIGNANT);
        utilEtudiant = creerUtilisateur("Etud", "Etudiant", "etudiant@ensam.ma", Role.ETUDIANT);
    }

    private Utilisateur creerUtilisateur(String nom, String prenom, String email, Role role) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(nom);
        utilisateur.setPrenom(prenom);
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse("$2a$10$dummyHashPourSmokeTest");
        utilisateur.setRole(role);
        utilisateur.setActif(true);
        return utilisateurRepo.save(utilisateur);
    }

    private void creerClasseEtMatiere() {
        classe = new Classe();
        classe.setNom("GI3-SMOKE");
        classe.setNiveau("3");
        classe.setFiliere("Genie Informatique");
        classe.setAnneeUniversitaire("2026-2027");
        classeRepo.save(classe);

        matiere = new Matiere();
        matiere.setCode("SMT001");
        matiere.setNom("Mathématiques");
        matiere.setVolumeHoraire(60);
        matiereRepo.save(matiere);
    }

    private void creerEnseignantEtEtudiant() {
        enseignant = new Enseignant();
        enseignant.setMatricule("SMENS001");
        enseignant.setSpecialite("Mathématiques");
        enseignant.setUtilisateur(utilProf);
        enseignantRepo.save(enseignant);

        etudiant = new Etudiant();
        etudiant.setNumeroInscription("SMETU001");
        etudiant.setDateInscription(LocalDate.of(2026, 9, 1));
        etudiant.setUtilisateur(utilEtudiant);
        etudiant.setClasse(classe);
        etudiantRepo.save(etudiant);
    }

    private void creerAffectationEtSeance() {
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

    private void creerAbsenceEtJustificatif() {
        absence = new Absence();
        absence.setSeance(seance);
        absence.setEtudiant(etudiant);
        absence.setEnseignant(enseignant);
        absence.setDateEnregistrement(LocalDateTime.now());
        absence.setDuree(120);
        absence.setMotif("Maladie");
        absenceRepo.save(absence);

        justificatif = new Justificatif();
        justificatif.setAbsence(absence);
        justificatif.setMotif("Certificat médical");
        justificatif.setCheminFichier("smoke-test.pdf");
        justificatif.setDateSoumission(LocalDateTime.now());
        justificatif.setStatut(StatutJustificatif.EN_ATTENTE);
        justificatifRepo.save(justificatif);
    }

    private void pageOk(String url, String vue) throws Exception {
        verifierPage(url, vue, false);
    }

    private void listeOk(String url, String vue) throws Exception {
        verifierPage(url, vue, true);
    }

    private void verifierPage(String url, String vue, boolean avecItems) throws Exception {
        ResultActions result = mockMvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(view().name(vue));
        if (avecItems) {
            result.andExpect(model().attributeExists("items"));
        }
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageLogin() throws Exception {
        pageOk("/login", "auth/login");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageAdminDashboard() throws Exception {
        pageOk("/admin/dashboard", "admin/dashboard");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageAdminAbsences() throws Exception {
        listeOk("/admin/absences", "admin/absences");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageAdminEtudiants() throws Exception {
        listeOk("/admin/etudiants", "admin/etudiants");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageAdminEtudiantNouveau() throws Exception {
        pageOk("/admin/etudiants/nouveau", "admin/etudiant-form");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageAdminEtudiantDetail() throws Exception {
        pageOk("/admin/etudiants/" + etudiant.getId(), "admin/etudiant-detail");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageAdminEtudiantModifier() throws Exception {
        pageOk("/admin/etudiants/" + etudiant.getId() + "/modifier", "admin/etudiant-form");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageAdminEnseignants() throws Exception {
        listeOk("/admin/enseignants", "admin/enseignants");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageAdminEnseignantNouveau() throws Exception {
        pageOk("/admin/enseignants/nouveau", "admin/enseignant-form");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageAdminEnseignantModifier() throws Exception {
        pageOk("/admin/enseignants/" + enseignant.getId() + "/modifier", "admin/enseignant-form");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageAdminClasses() throws Exception {
        listeOk("/admin/classes", "admin/classes");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageAdminClasseNouvelle() throws Exception {
        pageOk("/admin/classes/nouveau", "admin/classe-form");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageAdminClasseModifier() throws Exception {
        pageOk("/admin/classes/" + classe.getId() + "/modifier", "admin/classe-form");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageAdminMatieres() throws Exception {
        listeOk("/admin/matieres", "admin/matieres");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageAdminMatiereNouvelle() throws Exception {
        pageOk("/admin/matieres/nouveau", "admin/matiere-form");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageAdminMatiereModifier() throws Exception {
        pageOk("/admin/matieres/" + matiere.getId() + "/modifier", "admin/matiere-form");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageAdminAffectations() throws Exception {
        listeOk("/admin/affectations", "admin/affectations");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageAdminJustificatifs() throws Exception {
        listeOk("/admin/justificatifs", "admin/justificatifs");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageAdminJustificatifDetail() throws Exception {
        pageOk("/admin/justificatifs/" + justificatif.getId(), "admin/justificatif-detail");
    }

    @Test
    @WithMockUser(username = "prof@ensam.ma", roles = "ENSEIGNANT")
    void pageEnseignantSeances() throws Exception {
        listeOk("/enseignant/seances", "enseignant/seances");
    }

    @Test
    @WithMockUser(username = "prof@ensam.ma", roles = "ENSEIGNANT")
    void pageEnseignantSeanceNouvelle() throws Exception {
        pageOk("/enseignant/seances/nouvelle", "enseignant/seance-form");
    }

    @Test
    @WithMockUser(username = "prof@ensam.ma", roles = "ENSEIGNANT")
    void pageEnseignantSeanceModifier() throws Exception {
        pageOk("/enseignant/seances/" + seance.getId() + "/modifier", "enseignant/seance-form");
    }

    @Test
    @WithMockUser(username = "prof@ensam.ma", roles = "ENSEIGNANT")
    void pageEnseignantAbsenceSaisie() throws Exception {
        pageOk("/enseignant/absences/seance/" + seance.getId(), "enseignant/absence-saisie");
    }

    @Test
    @WithMockUser(username = "prof@ensam.ma", roles = "ENSEIGNANT")
    void pageEnseignantAbsences() throws Exception {
        listeOk("/enseignant/absences", "enseignant/absences");
    }

    @Test
    @WithMockUser(username = "prof@ensam.ma", roles = "ENSEIGNANT")
    void pageEnseignantAbsenceModifier() throws Exception {
        pageOk("/enseignant/absences/" + absence.getId() + "/modifier", "enseignant/absence-form");
    }

    @Test
    @WithMockUser(username = "prof@ensam.ma", roles = "ENSEIGNANT")
    void pageEnseignantStatistiques() throws Exception {
        pageOk("/enseignant/statistiques", "enseignant/statistiques");
    }

    @Test
    @WithMockUser(username = "etudiant@ensam.ma", roles = "ETUDIANT")
    void pageEtudiantMesAbsences() throws Exception {
        listeOk("/etudiant/mes-absences", "etudiant/mes-absences");
    }

    @Test
    @WithMockUser(username = "etudiant@ensam.ma", roles = "ETUDIANT")
    void pageEtudiantJustificatifs() throws Exception {
        listeOk("/etudiant/justificatifs", "etudiant/justificatifs");
    }

    @Test
    @WithMockUser(username = "etudiant@ensam.ma", roles = "ETUDIANT")
    void pageEtudiantJustificatifNouveau() throws Exception {
        pageOk("/etudiant/justificatifs/nouveau?absenceId=" + absence.getId(),
                "etudiant/justificatif-form");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageErreur403() throws Exception {
        pageOk("/403", "error/403");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageErreur404() throws Exception {
        pageOk("/404", "error/404");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void pageErreur500() throws Exception {
        pageOk("/500", "error/500");
    }

    @Test
    @WithMockUser(username = "admin@ensam.ma", roles = "ADMIN")
    void racineAdminRedirigeVersDashboard() throws Exception {
        mockMvc.perform(get("/")).andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    @WithMockUser(username = "prof@ensam.ma", roles = "ENSEIGNANT")
    void racineEnseignantRedirigeVersSeances() throws Exception {
        mockMvc.perform(get("/")).andExpect(redirectedUrl("/enseignant/seances"));
    }

    @Test
    @WithMockUser(username = "etudiant@ensam.ma", roles = "ETUDIANT")
    void racineEtudiantRedirigeVersMesAbsences() throws Exception {
        mockMvc.perform(get("/")).andExpect(redirectedUrl("/etudiant/mes-absences"));
    }

    @Test
    @WithMockUser(username = "etudiant@ensam.ma", roles = "ETUDIANT")
    void etudiantAccesAdminDashboardInterdit() throws Exception {
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
    }
}
