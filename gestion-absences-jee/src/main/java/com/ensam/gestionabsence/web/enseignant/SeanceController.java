package com.ensam.gestionabsence.web.enseignant;

import com.ensam.gestionabsence.dao.entities.Seance;
import com.ensam.gestionabsence.dto.SeanceForm;
import com.ensam.gestionabsence.service.AffectationService;
import com.ensam.gestionabsence.service.SeanceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/enseignant/seances")
public class SeanceController {

    @Autowired
    private SeanceService seanceManager;
    @Autowired
    private AffectationService affectationManager;

    @GetMapping
    public String lister(Model model, Principal principal) {
        model.addAttribute("items", seanceManager.listerPourEnseignant(principal.getName()));
        return "enseignant/seances";
    }

    @GetMapping("/nouvelle")
    public String nouvelle(Model model, Principal principal) {
        model.addAttribute("form", new SeanceForm());
        ajouterAffectations(model, principal);
        return "enseignant/seance-form";
    }

    @PostMapping("/nouvelle")
    public String creer(@Valid @ModelAttribute("form") SeanceForm form,
                        BindingResult bindingResult, Model model,
                        Principal principal, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            ajouterAffectations(model, principal);
            return "enseignant/seance-form";
        }
        seanceManager.creer(principal.getName(), form);
        redirect.addFlashAttribute("message", "Séance créée avec succès.");
        return "redirect:/enseignant/seances";
    }

    @GetMapping("/{id}/modifier")
    public String modifierForm(@PathVariable Long id, Model model, Principal principal) {
        Seance seance = seanceManager.trouverPourEnseignant(id, principal.getName());
        model.addAttribute("form", versForm(seance));
        model.addAttribute("id", id);
        ajouterAffectations(model, principal);
        return "enseignant/seance-form";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("form") SeanceForm form,
                           BindingResult bindingResult, Model model,
                           Principal principal, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("id", id);
            ajouterAffectations(model, principal);
            return "enseignant/seance-form";
        }
        seanceManager.modifier(id, principal.getName(), form);
        redirect.addFlashAttribute("message", "Séance modifiée avec succès.");
        return "redirect:/enseignant/seances";
    }

    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        seanceManager.annuler(id, principal.getName());
        redirect.addFlashAttribute("message", "Séance annulée.");
        return "redirect:/enseignant/seances";
    }

    private void ajouterAffectations(Model model, Principal principal) {
        model.addAttribute("affectations", affectationManager.listerPourEnseignant(principal.getName()));
    }

    private SeanceForm versForm(Seance seance) {
        SeanceForm form = new SeanceForm();
        form.setAffectationId(seance.getAffectation().getId());
        form.setDateSeance(seance.getDateSeance());
        form.setHeureDebut(seance.getHeureDebut());
        form.setHeureFin(seance.getHeureFin());
        form.setSalle(seance.getSalle());
        form.setStatut(seance.getStatut());
        return form;
    }
}
