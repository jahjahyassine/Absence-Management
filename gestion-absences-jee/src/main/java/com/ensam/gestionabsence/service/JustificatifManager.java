package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Absence;
import com.ensam.gestionabsence.dao.entities.Justificatif;
import com.ensam.gestionabsence.dao.entities.Utilisateur;
import com.ensam.gestionabsence.dao.enums.Role;
import com.ensam.gestionabsence.dao.enums.StatutJustificatif;
import com.ensam.gestionabsence.dao.repositories.AbsenceRepository;
import com.ensam.gestionabsence.dao.repositories.JustificatifRepository;
import com.ensam.gestionabsence.dao.repositories.UtilisateurRepository;
import com.ensam.gestionabsence.dto.JustificatifForm;
import com.ensam.gestionabsence.exception.AccesRefuseException;
import com.ensam.gestionabsence.exception.BusinessRuleException;
import com.ensam.gestionabsence.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class JustificatifManager implements JustificatifService {

    @Autowired
    private JustificatifRepository justificatifRepository;
    @Autowired
    private AbsenceRepository absenceRepository;
    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Value("${app.upload-dir}")
    private String uploadDir;

    @Override
    @Transactional
    public void soumettre(String email, JustificatifForm f) {
        Absence absence = absenceRepository.findById(f.getAbsenceId())
                .orElseThrow(() -> new ResourceNotFoundException("Absence introuvable : " + f.getAbsenceId()));
        // RG10 : l'étudiant ne justifie que ses propres absences
        if (!absence.getEtudiant().getUtilisateur().getEmail().equals(email)) {
            throw new AccesRefuseException("Cette absence n'appartient pas à cet étudiant.");
        }
        // un seul justificatif actif (EN_ATTENTE ou ACCEPTE) par absence
        if (justificatifRepository.existsByAbsenceIdAndStatutIn(f.getAbsenceId(),
                List.of(StatutJustificatif.EN_ATTENTE, StatutJustificatif.ACCEPTE))) {
            throw new BusinessRuleException("Un justificatif est déjà en attente ou accepté pour cette absence.");
        }
        String cheminFichier = enregistrerFichier(f.getFichier());
        justificatifRepository.save(construireJustificatif(absence, f, cheminFichier));
    }

    @Override
    public List<Justificatif> listerPourEtudiant(String email) {
        return justificatifRepository.findByAbsenceEtudiantUtilisateurEmail(email);
    }

    @Override
    public List<Justificatif> listerPourAdmin(StatutJustificatif statutOuNull) {
        if (statutOuNull == null) {
            return justificatifRepository.findAll();
        }
        return justificatifRepository.findByStatut(statutOuNull);
    }

    @Override
    public Justificatif trouver(Long id) {
        return justificatifRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Justificatif introuvable : " + id));
    }

    @Override
    @Transactional
    public void traiter(Long id, boolean accepte, String commentaire, String adminEmail) {
        // RG09 : le commentaire est limité à 255 caractères
        if (commentaire != null && commentaire.length() > 255) {
            throw new BusinessRuleException("Le commentaire ne doit pas dépasser 255 caractères.");
        }
        Utilisateur administrateur = utilisateurRepository.findByEmail(adminEmail);
        // RG09 : seul un administrateur traite les justificatifs
        if (administrateur == null || administrateur.getRole() != Role.ADMIN) {
            throw new AccesRefuseException("Seul un administrateur peut traiter un justificatif.");
        }
        Justificatif justificatif = trouver(id);
        // RG09 : un justificatif ne peut être traité que s'il est en attente
        if (justificatif.getStatut() != StatutJustificatif.EN_ATTENTE) {
            throw new BusinessRuleException("Ce justificatif a déjà été traité.");
        }
        justificatif.setStatut(accepte ? StatutJustificatif.ACCEPTE : StatutJustificatif.REFUSE);
        justificatif.setCommentaireAdmin(commentaire);
        justificatif.setDateTraitement(LocalDateTime.now());
        justificatif.setAdministrateur(administrateur);
        justificatifRepository.save(justificatif);
    }

    @Override
    @Transactional
    public Resource chargerFichier(Long id, String email) {
        Justificatif justificatif = trouver(id);
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email);
        // RG10 : seul l'étudiant propriétaire ou un administrateur peut télécharger le fichier
        boolean proprietaire = justificatif.getAbsence().getEtudiant().getUtilisateur().getEmail().equals(email);
        boolean administrateur = utilisateur != null && utilisateur.getRole() == Role.ADMIN;
        if (!proprietaire && !administrateur) {
            throw new AccesRefuseException("Ce justificatif ne vous appartient pas.");
        }
        Path chemin = Paths.get(uploadDir, justificatif.getCheminFichier());
        if (!Files.exists(chemin)) {
            throw new ResourceNotFoundException("Fichier introuvable : " + justificatif.getCheminFichier());
        }
        try {
            return new UrlResource(chemin.toUri());
        } catch (MalformedURLException e) {
            throw new ResourceNotFoundException("Fichier introuvable : " + justificatif.getCheminFichier());
        }
    }

    private Justificatif construireJustificatif(Absence absence, JustificatifForm f, String cheminFichier) {
        Justificatif justificatif = new Justificatif();
        justificatif.setMotif(f.getMotif());
        justificatif.setCheminFichier(cheminFichier);
        justificatif.setDateSoumission(LocalDateTime.now());
        justificatif.setStatut(StatutJustificatif.EN_ATTENTE);
        justificatif.setAbsence(absence);
        return justificatif;
    }

    private String enregistrerFichier(MultipartFile fichier) {
        String extension = extraireExtension(fichier.getOriginalFilename());
        // seuls les fichiers PDF, PNG et JPG sont acceptés
        if (!extension.equals(".pdf") && !extension.equals(".png")
                && !extension.equals(".jpg") && !extension.equals(".jpeg")) {
            throw new BusinessRuleException("Le fichier doit être au format PDF, PNG ou JPG.");
        }
        if (fichier.getSize() > 5 * 1024 * 1024) {
            throw new BusinessRuleException("Le fichier ne doit pas dépasser 5 Mo.");
        }
        String nomFichier = UUID.randomUUID() + extension;
        try {
            fichier.transferTo(Paths.get(uploadDir, nomFichier));
        } catch (IOException e) {
            throw new BusinessRuleException("Impossible d'enregistrer le fichier.");
        }
        return nomFichier;
    }

    private String extraireExtension(String nomOriginal) {
        if (nomOriginal == null || !nomOriginal.contains(".")) {
            return "";
        }
        return nomOriginal.substring(nomOriginal.lastIndexOf('.')).toLowerCase();
    }
}
