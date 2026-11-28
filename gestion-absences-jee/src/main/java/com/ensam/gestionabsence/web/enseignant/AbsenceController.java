package com.ensam.gestionabsence.web.enseignant;

import com.ensam.gestionabsence.dao.entities.Absence;
import com.ensam.gestionabsence.dto.AbsenceForm;
import com.ensam.gestionabsence.service.AbsenceService;
import com.ensam.gestionabsence.service.ClasseService;
import com.ensam.gestionabsence.service.MatiereService;
import com.ensam.gestionabsence.service.SeanceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/enseignant/absences")
public class AbsenceController {

    @Autowired
    private AbsenceService absenceManager;
    @Autowired
    private SeanceService seanceManager;
    @Autowired
    private ClasseService classeManager;
    @Autowired
    private MatiereService matiereManager;

    @GetMapping("/seance/{seanceId}")
    public String saisie(@PathVariable Long seanceId, Model model, Principal principal) {
        model.addAttribute("seance", seanceManager.trouverPourEnseignant(seanceId, principal.getName()));
        model.addAttribute("etudiants", absenceManager.etudiantsDeLaSeance(seanceId, principal.getName()));
        Map<Long, Boolean> dejaAbsents = new LinkedHashMap<Long, Boolean>();
        for (Long etudiantId : absenceManager.idsDejaAbsents(seanceId)) {
            dejaAbsents.put(etudiantId, Boolean.TRUE);
        }
        model.addAttribute("dejaAbsents", dejaAbsents);
        return "enseignant/absence-saisie";
    }

    @PostMapping("/seance/{seanceId}")
    public String enregistrer(@PathVariable Long seanceId,
                              @RequestParam(name = "etudiantIds", required = false) List<Long> etudiantIds,
                              Principal principal, RedirectAttributes redirect) {
        absenceManager.enregistrer(seanceId, listeOuVide(etudiantIds), principal.getName());
        redirect.addFlashAttribute("message", "Absences enregistrées avec succès.");
        return "redirect:/enseignant/absences/seance/" + seanceId;
    }

    @GetMapping
    public String lister(Model model,
                         @RequestParam(name = "page", defaultValue = "0") int page,
                         @RequestParam(name = "taille", defaultValue = "6") int taille,
                         @RequestParam(name = "classeId", required = false) Long classeId,
                         @RequestParam(name = "matiereId", required = false) Long matiereId,
                         @RequestParam(name = "du", required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
                         @RequestParam(name = "au", required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au,
                         Principal principal) {
        Page<Absence> resultat = absenceManager.listerPourEnseignant(
                principal.getName(), classeId, matiereId, du, au, page, taille);
        model.addAttribute("items", resultat.getContent());
        model.addAttribute("pages", construirePages(resultat));
        model.addAttribute("page", page);
        model.addAttribute("classeId", classeId);
        model.addAttribute("matiereId", matiereId);
        model.addAttribute("du", du);
        model.addAttribute("au", au);
        model.addAttribute("classes", classeManager.lister());
        model.addAttribute("matieres", matiereManager.lister());
        return "enseignant/absences";
    }

    @GetMapping("/{id}/modifier")
    public String modifierForm(@PathVariable Long id, Model model, Principal principal) {
        Absence absence = absenceManager.trouver(id, principal.getName());
        model.addAttribute("item", absence);
        model.addAttribute("form", versForm(absence));
        return "enseignant/absence-form";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("form") AbsenceForm form,
                           BindingResult bindingResult, Model model,
                           Principal principal, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("item", absenceManager.trouver(id, principal.getName()));
            return "enseignant/absence-form";
        }
        absenceManager.modifier(id, form.getDuree(), form.getMotif(), principal.getName());
        redirect.addFlashAttribute("message", "Absence modifiée avec succès.");
        return "redirect:/enseignant/absences";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        absenceManager.supprimer(id, principal.getName());
        redirect.addFlashAttribute("message", "Absence supprimée avec succès.");
        return "redirect:/enseignant/absences";
    }

    private List<Long> listeOuVide(List<Long> etudiantIds) {
        if (etudiantIds == null) {
            return List.of();
        }
        return etudiantIds;
    }

    private int[] construirePages(Page<Absence> resultat) {
        int[] pages = new int[resultat.getTotalPages()];
        for (int i = 0; i < pages.length; i++) {
            pages[i] = i;
        }
        return pages;
    }

    private AbsenceForm versForm(Absence absence) {
        AbsenceForm form = new AbsenceForm();
        form.setDuree(absence.getDuree());
        form.setMotif(absence.getMotif());
        return form;
    }
}
