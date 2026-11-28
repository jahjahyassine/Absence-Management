package com.ensam.gestionabsence.web.admin;

import com.ensam.gestionabsence.dao.entities.Absence;
import com.ensam.gestionabsence.service.AbsenceService;
import com.ensam.gestionabsence.service.ClasseService;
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

import java.time.LocalDate;

@Controller
@RequestMapping("/admin")
public class DashboardController {

    @Autowired
    private StatistiqueService statistiqueManager;
    @Autowired
    private AbsenceService absenceManager;
    @Autowired
    private ClasseService classeManager;
    @Autowired
    private MatiereService matiereManager;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", statistiqueManager.globales());
        return "admin/dashboard";
    }

    @GetMapping("/absences")
    public String absences(Model model,
                           @RequestParam(name = "page", defaultValue = "0") int page,
                           @RequestParam(name = "taille", defaultValue = "6") int taille,
                           @RequestParam(name = "search", defaultValue = "") String keyword,
                           @RequestParam(name = "classeId", required = false) Long classeId,
                           @RequestParam(name = "matiereId", required = false) Long matiereId,
                           @RequestParam(name = "du", required = false)
                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
                           @RequestParam(name = "au", required = false)
                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au) {
        Page<Absence> resultat = absenceManager.listerToutes(classeId, matiereId, du, au, page, taille);
        model.addAttribute("items", resultat.getContent());
        model.addAttribute("pages", construirePages(resultat));
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
        model.addAttribute("classeId", classeId);
        model.addAttribute("matiereId", matiereId);
        model.addAttribute("du", du);
        model.addAttribute("au", au);
        model.addAttribute("classes", classeManager.lister());
        model.addAttribute("matieres", matiereManager.lister());
        return "admin/absences";
    }

    private int[] construirePages(Page<Absence> resultat) {
        int[] pages = new int[resultat.getTotalPages()];
        for (int i = 0; i < pages.length; i++) {
            pages[i] = i;
        }
        return pages;
    }
}
