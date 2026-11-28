package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Enseignant;
import com.ensam.gestionabsence.dao.entities.Utilisateur;
import com.ensam.gestionabsence.dao.enums.Role;
import com.ensam.gestionabsence.dao.repositories.EnseignantRepository;
import com.ensam.gestionabsence.dao.repositories.UtilisateurRepository;
import com.ensam.gestionabsence.dto.EnseignantForm;
import com.ensam.gestionabsence.exception.BusinessRuleException;
import com.ensam.gestionabsence.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class EnseignantManager implements EnseignantService {

    @Autowired
    private EnseignantRepository enseignantRepository;
    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private final BCryptPasswordEncoder encodeur = new BCryptPasswordEncoder();

    @Override
    public Page<Enseignant> rechercher(String keyword, int page, int taille) {
        return enseignantRepository.rechercher(keyword, PageRequest.of(page, taille));
    }

    @Override
    public Enseignant trouver(Long id) {
        return enseignantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant introuvable : " + id));
    }

    @Override
    @Transactional
    public void creer(EnseignantForm f) {
        // RG01 : email et matricule uniques
        if (utilisateurRepository.existsByEmail(f.getEmail())) {
            throw new BusinessRuleException("Cet email est déjà utilisé.");
        }
        if (enseignantRepository.existsByMatricule(f.getMatricule())) {
            throw new BusinessRuleException("Ce matricule est déjà utilisé.");
        }
        Utilisateur utilisateur = construireUtilisateur(f);
        utilisateurRepository.save(utilisateur);
        enseignantRepository.save(construireEnseignant(f, utilisateur));
    }

    @Override
    @Transactional
    public void modifier(Long id, EnseignantForm f) {
        Enseignant enseignant = trouver(id);
        Utilisateur utilisateur = enseignant.getUtilisateur();
        // RG01 : email et matricule uniques
        if (!utilisateur.getEmail().equals(f.getEmail()) && utilisateurRepository.existsByEmail(f.getEmail())) {
            throw new BusinessRuleException("Cet email est déjà utilisé.");
        }
        if (!enseignant.getMatricule().equals(f.getMatricule())
                && enseignantRepository.existsByMatricule(f.getMatricule())) {
            throw new BusinessRuleException("Ce matricule est déjà utilisé.");
        }
        utilisateur.setNom(f.getNom());
        utilisateur.setPrenom(f.getPrenom());
        utilisateur.setEmail(f.getEmail());
        // le mot de passe n'est pas modifié
        utilisateurRepository.save(utilisateur);
        enseignant.setMatricule(f.getMatricule());
        enseignant.setSpecialite(f.getSpecialite());
        enseignantRepository.save(enseignant);
    }

    @Override
    @Transactional
    public void basculerActif(Long id) {
        Enseignant enseignant = trouver(id);
        Utilisateur utilisateur = enseignant.getUtilisateur();
        utilisateur.setActif(!utilisateur.isActif());
        utilisateurRepository.save(utilisateur);
    }

    private Utilisateur construireUtilisateur(EnseignantForm f) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(f.getNom());
        utilisateur.setPrenom(f.getPrenom());
        utilisateur.setEmail(f.getEmail());
        // mot de passe initial = matricule
        utilisateur.setMotDePasse(encodeur.encode(f.getMatricule()));
        utilisateur.setRole(Role.ENSEIGNANT);
        utilisateur.setActif(true);
        return utilisateur;
    }

    private Enseignant construireEnseignant(EnseignantForm f, Utilisateur utilisateur) {
        Enseignant enseignant = new Enseignant();
        enseignant.setMatricule(f.getMatricule());
        enseignant.setSpecialite(f.getSpecialite());
        enseignant.setUtilisateur(utilisateur);
        return enseignant;
    }
}
