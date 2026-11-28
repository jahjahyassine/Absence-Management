package com.ensam.gestionabsence.web.admin;

import com.ensam.gestionabsence.dao.entities.Enseignant;
import com.ensam.gestionabsence.dto.EnseignantForm;
import com.ensam.gestionabsence.service.EnseignantService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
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

@Controller
@RequestMapping("/admin/enseignants")
public class EnseignantController {

    @Autowired
    private EnseignantService enseignantManager;

    @GetMapping
    public String lister(Model model,
                         @RequestParam(name = "page", defaultValue = "0") int page,
                         @RequestParam(name = "taille", defaultValue = "6") int taille,
                         @RequestParam(name = "search", defaultValue = "") String keyword) {
        Page<Enseignant> resultat = enseignantManager.rechercher(keyword, page, taille);
        model.addAttribute("items", resultat.getContent());
        model.addAttribute("pages", construirePages(resultat));
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
        return "admin/enseignants";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("form", new EnseignantForm());
        return "admin/enseignant-form";
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute("form") EnseignantForm form,
                        BindingResult bindingResult, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return "admin/enseignant-form";
        }
        enseignantManager.creer(form);
        redirect.addFlashAttribute("message", "Enseignant créé avec succès.");
        return "redirect:/admin/enseignants";
    }

    @GetMapping("/{id}/modifier")
    public String modifierForm(@PathVariable Long id, Model model) {
        Enseignant enseignant = enseignantManager.trouver(id);
        model.addAttribute("form", versForm(enseignant));
        model.addAttribute("id", id);
        return "admin/enseignant-form";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("form") EnseignantForm form,
                           BindingResult bindingResult, Model model,
                           RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("id", id);
            return "admin/enseignant-form";
        }
        enseignantManager.modifier(id, form);
        redirect.addFlashAttribute("message", "Enseignant modifié avec succès.");
        return "redirect:/admin/enseignants";
    }

    @PostMapping("/{id}/actif")
    public String basculerActif(@PathVariable Long id, RedirectAttributes redirect) {
        enseignantManager.basculerActif(id);
        redirect.addFlashAttribute("message", "Statut du compte mis à jour.");
        return "redirect:/admin/enseignants";
    }

    private int[] construirePages(Page<Enseignant> resultat) {
        int[] pages = new int[resultat.getTotalPages()];
        for (int i = 0; i < pages.length; i++) {
            pages[i] = i;
        }
        return pages;
    }

    private EnseignantForm versForm(Enseignant enseignant) {
        EnseignantForm form = new EnseignantForm();
        form.setNom(enseignant.getUtilisateur().getNom());
        form.setPrenom(enseignant.getUtilisateur().getPrenom());
        form.setEmail(enseignant.getUtilisateur().getEmail());
        form.setMatricule(enseignant.getMatricule());
        form.setSpecialite(enseignant.getSpecialite());
        return form;
    }
}
