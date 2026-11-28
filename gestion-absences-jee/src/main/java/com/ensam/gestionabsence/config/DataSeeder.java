package com.ensam.gestionabsence.config;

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
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
@Profile("dev")
public class DataSeeder {

    @Autowired
    private UtilisateurRepository utilisateurRepository;
    @Autowired
    private ClasseRepository classeRepository;
    @Autowired
    private MatiereRepository matiereRepository;
    @Autowired
    private EnseignantRepository enseignantRepository;
    @Autowired
    private EtudiantRepository etudiantRepository;
    @Autowired
    private AffectationRepository affectationRepository;
    @Autowired
    private SeanceRepository seanceRepository;
    @Autowired
    private AbsenceRepository absenceRepository;

    private final BCryptPasswordEncoder encodeur = new BCryptPasswordEncoder();

    @PostConstruct
    public void initialiser() {
        if (utilisateurRepository.findByEmail("admin@ensam.ma") != null) {
            return;
        }
        creerUtilisateur("Admin", "Admin", "admin@ensam.ma", "admin123", Role.ADMIN);
        Classe gi3 = creerClasse();
        Matiere jee = creerMatiere();
        Enseignant enseignant = creerEnseignant();
        Etudiant etudiant = creerEtudiant(gi3);
        Affectation affectation = creerAffectation(enseignant, gi3, jee);
        Seance seance = creerSeance(affectation);
        creerAbsence(etudiant, seance, enseignant);
    }

    private Utilisateur creerUtilisateur(String nom, String prenom, String email, String motDePasse, Role role) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(nom);
        utilisateur.setPrenom(prenom);
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(encodeur.encode(motDePasse));
        utilisateur.setRole(role);
        utilisateur.setActif(true);
        return utilisateurRepository.save(utilisateur);
    }

    private Classe creerClasse() {
        Classe classe = new Classe();
        classe.setNom("GI3");
        classe.setNiveau("3");
        classe.setFiliere("Génie Informatique");
        classe.setAnneeUniversitaire("2026-2027");
        return classeRepository.save(classe);
    }

    private Matiere creerMatiere() {
        Matiere matiere = new Matiere();
        matiere.setCode("JEE");
        matiere.setNom("Java Enterprise Edition");
        matiere.setDescription("Développement Java EE");
        matiere.setVolumeHoraire(60);
        return matiereRepository.save(matiere);
    }

    private Enseignant creerEnseignant() {
        Utilisateur utilisateur = creerUtilisateur("Dupont", "Jean", "prof@ensam.ma", "prof123", Role.ENSEIGNANT);
        Enseignant enseignant = new Enseignant();
        enseignant.setMatricule("ENS001");
        enseignant.setSpecialite("Java EE");
        enseignant.setUtilisateur(utilisateur);
        return enseignantRepository.save(enseignant);
    }

    private Etudiant creerEtudiant(Classe classe) {
        Utilisateur utilisateur = creerUtilisateur("Alami", "Sara", "etudiant@ensam.ma", "etudiant123", Role.ETUDIANT);
        Etudiant etudiant = new Etudiant();
        etudiant.setNumeroInscription("ETU001");
        etudiant.setDateInscription(LocalDate.of(2026, 9, 1));
        etudiant.setUtilisateur(utilisateur);
        etudiant.setClasse(classe);
        return etudiantRepository.save(etudiant);
    }

    private Affectation creerAffectation(Enseignant enseignant, Classe classe, Matiere matiere) {
        Affectation affectation = new Affectation();
        affectation.setEnseignant(enseignant);
        affectation.setClasse(classe);
        affectation.setMatiere(matiere);
        return affectationRepository.save(affectation);
    }

    private Seance creerSeance(Affectation affectation) {
        Seance seance = new Seance();
        seance.setDateSeance(LocalDate.of(2026, 11, 30));
        seance.setHeureDebut(LocalTime.of(8, 30));
        seance.setHeureFin(LocalTime.of(10, 30));
        seance.setSalle("A101");
        seance.setStatut(StatutSeance.PROGRAMMEE);
        seance.setAffectation(affectation);
        return seanceRepository.save(seance);
    }

    private void creerAbsence(Etudiant etudiant, Seance seance, Enseignant enseignant) {
        Absence absence = new Absence();
        absence.setEtudiant(etudiant);
        absence.setSeance(seance);
        absence.setEnseignant(enseignant);
        absence.setDateEnregistrement(LocalDateTime.now());
        absence.setDuree(120);
        absence.setMotif("Absence non justifiée");
        absenceRepository.save(absence);
    }
}
