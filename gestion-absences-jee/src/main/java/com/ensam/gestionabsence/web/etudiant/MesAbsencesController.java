package com.ensam.gestionabsence.web.etudiant;

import com.ensam.gestionabsence.dao.entities.Absence;
import com.ensam.gestionabsence.dao.entities.Justificatif;
import com.ensam.gestionabsence.dao.enums.StatutJustificatif;
import com.ensam.gestionabsence.service.AbsenceService;
import com.ensam.gestionabsence.service.JustificatifService;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/etudiant/mes-absences")
public class MesAbsencesController {

    @Autowired
    private AbsenceService absenceManager;
    @Autowired
    private StatistiqueService statistiqueManager;
    @Autowired
    private MatiereService matiereManager;
    @Autowired
    private JustificatifService justificatifManager;

    @GetMapping
    public String lister(Model model,
                         @RequestParam(name = "page", defaultValue = "0") int page,
                         @RequestParam(name = "taille", defaultValue = "6") int taille,
                         @RequestParam(name = "matiereId", required = false) Long matiereId,
                         @RequestParam(name = "du", required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
                         @RequestParam(name = "au", required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au,
                         Principal principal) {
        Page<Absence> resultat = absenceManager.listerPourEtudiant(
                principal.getName(), matiereId, du, au, page, taille);
        Map<Long, Boolean> justifiees = new LinkedHashMap<Long, Boolean>();
        for (Absence a : resultat.getContent()) {
            justifiees.put(a.getId(), absenceManager.estJustifiee(a));
        }
        Map<Long, Boolean> justificatifsActifs = construireJustificatifsActifs(
                resultat.getContent(), justificatifManager.listerPourEtudiant(principal.getName()));
        model.addAttribute("items", resultat.getContent());
        model.addAttribute("stats", statistiqueManager.pourEtudiant(principal.getName()));
        model.addAttribute("matieres", matiereManager.lister());
        model.addAttribute("pages", construirePages(resultat));
        model.addAttribute("page", page);
        model.addAttribute("matiereId", matiereId);
        model.addAttribute("du", du);
        model.addAttribute("au", au);
        model.addAttribute("justifiees", justifiees);
        model.addAttribute("justificatifsActifs", justificatifsActifs);
        return "etudiant/mes-absences";
    }

    private Map<Long, Boolean> construireJustificatifsActifs(List<Absence> absences,
                                                             List<Justificatif> justificatifs) {
        Map<Long, Boolean> justificatifsActifs = new LinkedHashMap<Long, Boolean>();
        for (Absence a : absences) {
            justificatifsActifs.put(a.getId(), Boolean.FALSE);
        }
        for (Justificatif j : justificatifs) {
            if (j.getStatut() == StatutJustificatif.EN_ATTENTE
                    || j.getStatut() == StatutJustificatif.ACCEPTE) {
                justificatifsActifs.put(j.getAbsence().getId(), Boolean.TRUE);
            }
        }
        return justificatifsActifs;
    }

    private int[] construirePages(Page<Absence> resultat) {
        int[] pages = new int[resultat.getTotalPages()];
        for (int i = 0; i < pages.length; i++) {
            pages[i] = i;
        }
        return pages;
    }
}
