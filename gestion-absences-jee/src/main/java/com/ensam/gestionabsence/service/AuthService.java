package com.ensam.gestionabsence.service;

import com.ensam.gestionabsence.dao.entities.Utilisateur;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface AuthService extends UserDetailsService {

    Utilisateur trouverParEmail(String email);
}
