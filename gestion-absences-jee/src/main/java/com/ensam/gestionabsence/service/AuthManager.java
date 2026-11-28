package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Utilisateur;
import com.ensam.gestionabsence.dao.repositories.UtilisateurRepository;
import com.ensam.gestionabsence.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthManager implements AuthService {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email);
        // RG02 : un compte inactif ne peut pas se connecter
        if (utilisateur == null || !utilisateur.isActif()) {
            throw new UsernameNotFoundException("Compte introuvable ou désactivé : " + email);
        }
        List<SimpleGrantedAuthority> autorites = List.of(
                new SimpleGrantedAuthority("ROLE_" + utilisateur.getRole().name()));
        return new User(utilisateur.getEmail(), utilisateur.getMotDePasse(), autorites);
    }

    @Override
    public Utilisateur trouverParEmail(String email) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email);
        if (utilisateur == null) {
            throw new ResourceNotFoundException("Utilisateur introuvable : " + email);
        }
        return utilisateur;
    }
}
