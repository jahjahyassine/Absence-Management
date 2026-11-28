package com.ensam.gestionabsence.web.etudiant;

import com.ensam.gestionabsence.dao.entities.Absence;
import com.ensam.gestionabsence.service.AbsenceService;
import com.ensam.gestionabsence.service.MatiereService;
import com.ensam.gestionabsence.service.StatistiqueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.LocalDate;

@Controller
@RequestMapping("/etudiant/mes-absences")
public class MesAbsencesController {

    @Autowired
    private AbsenceService absenceManager;
    @Autowired
    private StatistiqueService statistiqueManager;
    @Autowired
    private MatiereService matiereManager;

    @GetMapping
    public String lister(Model model,
                         @RequestParam(name = "page", defaultValue = "0") int page,
                         @RequestParam(name = "taille", defaultValue = "6") int taille,
                         @RequestParam(name = "search", defaultValue = "") String keyword,
                         @RequestParam(name = "matiereId", required = false) Long matiereId,
                         @RequestParam(name = "du", required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
                         @RequestParam(name = "au", required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au,
                         Principal principal) {
        Page<Absence> resultat = absenceManager.listerPourEtudiant(
                principal.getName(), matiereId, du, au, page, taille);
        model.addAttribute("items", resultat.getContent());
        model.addAttribute("stats", statistiqueManager.pourEtudiant(principal.getName()));
        model.addAttribute("matieres", matiereManager.lister());
        model.addAttribute("pages", construirePages(resultat));
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
        model.addAttribute("matiereId", matiereId);
        model.addAttribute("du", du);
        model.addAttribute("au", au);
        return "etudiant/mes-absences";
    }

    private int[] construirePages(Page<Absence> resultat) {
        int[] pages = new int[resultat.getTotalPages()];
        for (int i = 0; i < pages.length; i++) {
            pages[i] = i;
        }
        return pages;
    }
}
