package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Classe;
import com.ensam.gestionabsence.dao.entities.Etudiant;
import com.ensam.gestionabsence.dao.entities.Utilisateur;
import com.ensam.gestionabsence.dao.enums.Role;
import com.ensam.gestionabsence.dao.repositories.ClasseRepository;
import com.ensam.gestionabsence.dao.repositories.EtudiantRepository;
import com.ensam.gestionabsence.dao.repositories.UtilisateurRepository;
import com.ensam.gestionabsence.dto.EtudiantForm;
import com.ensam.gestionabsence.exception.BusinessRuleException;
import com.ensam.gestionabsence.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class EtudiantManager implements EtudiantService {

    @Autowired
    private EtudiantRepository etudiantRepository;
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    @Autowired
    private ClasseRepository classeRepository;

    private final BCryptPasswordEncoder encodeur = new BCryptPasswordEncoder();

    @Override
    public Page<Etudiant> rechercher(String keyword, Long classeId, int page, int taille) {
        return etudiantRepository.rechercher(keyword, classeId, PageRequest.of(page, taille));
    }

    @Override
    public Etudiant trouver(Long id) {
        return etudiantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant introuvable : " + id));
    }

    @Override
    @Transactional
    public void creer(EtudiantForm f) {
        // RG01 : email et numéro d'inscription uniques
        if (utilisateurRepository.existsByEmail(f.getEmail())) {
            throw new BusinessRuleException("Cet email est déjà utilisé.");
        }
        if (etudiantRepository.existsByNumeroInscription(f.getNumeroInscription())) {
            throw new BusinessRuleException("Ce numéro d'inscription est déjà utilisé.");
        }
        // RG03 : un étudiant appartient obligatoirement à une classe
        Classe classe = classeRepository.findById(f.getClasseId())
                .orElseThrow(() -> new ResourceNotFoundException("Classe introuvable : " + f.getClasseId()));
        Utilisateur utilisateur = construireUtilisateur(f);
        utilisateurRepository.save(utilisateur);
        etudiantRepository.save(construireEtudiant(f, utilisateur, classe));
    }

    @Override
    @Transactional
    public void modifier(Long id, EtudiantForm f) {
        Etudiant etudiant = trouver(id);
        Utilisateur utilisateur = etudiant.getUtilisateur();
        // RG01 : email et numéro d'inscription uniques
        if (!utilisateur.getEmail().equals(f.getEmail()) && utilisateurRepository.existsByEmail(f.getEmail())) {
            throw new BusinessRuleException("Cet email est déjà utilisé.");
        }
        if (!etudiant.getNumeroInscription().equals(f.getNumeroInscription())
                && etudiantRepository.existsByNumeroInscription(f.getNumeroInscription())) {
            throw new BusinessRuleException("Ce numéro d'inscription est déjà utilisé.");
        }
        Classe classe = classeRepository.findById(f.getClasseId())
                .orElseThrow(() -> new ResourceNotFoundException("Classe introuvable : " + f.getClasseId()));
        utilisateur.setNom(f.getNom());
        utilisateur.setPrenom(f.getPrenom());
        utilisateur.setEmail(f.getEmail());
        // le mot de passe n'est pas modifié
        utilisateurRepository.save(utilisateur);
        etudiant.setNumeroInscription(f.getNumeroInscription());
        etudiant.setDateInscription(f.getDateInscription());
        etudiant.setClasse(classe);
        etudiantRepository.save(etudiant);
    }

    @Override
    @Transactional
    public void basculerActif(Long id) {
        Etudiant etudiant = trouver(id);
        Utilisateur utilisateur = etudiant.getUtilisateur();
        utilisateur.setActif(!utilisateur.isActif());
        utilisateurRepository.save(utilisateur);
    }

    private Utilisateur construireUtilisateur(EtudiantForm f) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(f.getNom());
        utilisateur.setPrenom(f.getPrenom());
        utilisateur.setEmail(f.getEmail());
        // mot de passe initial = numéro d'inscription
        utilisateur.setMotDePasse(encodeur.encode(f.getNumeroInscription()));
        utilisateur.setRole(Role.ETUDIANT);
        utilisateur.setActif(true);
        return utilisateur;
    }

    private Etudiant construireEtudiant(EtudiantForm f, Utilisateur utilisateur, Classe classe) {
        Etudiant etudiant = new Etudiant();
        etudiant.setNumeroInscription(f.getNumeroInscription());
        etudiant.setDateInscription(f.getDateInscription());
        etudiant.setUtilisateur(utilisateur);
        etudiant.setClasse(classe);
        return etudiant;
    }
}
