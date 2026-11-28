package com.ensam.gestionabsence.web;

import com.ensam.gestionabsence.dao.entities.Utilisateur;
import com.ensam.gestionabsence.dao.enums.Role;
import com.ensam.gestionabsence.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class AuthController {

    @Autowired
    private AuthService authManager;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/")
    public String accueil(Principal principal) {
        Utilisateur utilisateur = authManager.trouverParEmail(principal.getName());
        Role role = utilisateur.getRole();
        if (role == Role.ADMIN) {
            return "redirect:/admin/dashboard";
        }
        if (role == Role.ENSEIGNANT) {
            return "redirect:/enseignant/seances";
        }
        if (role == Role.ETUDIANT) {
            return "redirect:/etudiant/mes-absences";
        }
        return "redirect:/login";
    }
}
