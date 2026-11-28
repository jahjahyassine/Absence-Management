package com.ensam.gestionabsence.web.enseignant;

import com.ensam.gestionabsence.service.StatistiqueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

@Controller
@RequestMapping("/enseignant/statistiques")
public class StatistiqueEnseignantController {

    @Autowired
    private StatistiqueService statistiqueManager;

    @GetMapping
    public String statistiques(Model model, Principal principal) {
        model.addAttribute("stats", statistiqueManager.pourEnseignant(principal.getName()));
        return "enseignant/statistiques";
    }
}
