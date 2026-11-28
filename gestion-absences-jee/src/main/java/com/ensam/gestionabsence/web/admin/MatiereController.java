package com.ensam.gestionabsence.web.admin;

import com.ensam.gestionabsence.dao.entities.Matiere;
import com.ensam.gestionabsence.service.MatiereService;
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
@RequestMapping("/admin/matieres")
public class MatiereController {

    @Autowired
    private MatiereService matiereManager;

    @GetMapping
    public String lister(Model model,
                         @RequestParam(name = "page", defaultValue = "0") int page,
                         @RequestParam(name = "taille", defaultValue = "6") int taille,
                         @RequestParam(name = "search", defaultValue = "") String keyword) {
        Page<Matiere> resultat = matiereManager.rechercher(keyword, page, taille);
        model.addAttribute("items", resultat.getContent());
        model.addAttribute("pages", construirePages(resultat));
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
        return "admin/matieres";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("form", new Matiere());
        return "admin/matiere-form";
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute("form") Matiere form,
                        BindingResult bindingResult, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return "admin/matiere-form";
        }
        matiereManager.enregistrer(form);
        redirect.addFlashAttribute("message", "Matière créée avec succès.");
        return "redirect:/admin/matieres";
    }

    @GetMapping("/{id}/modifier")
    public String modifierForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", matiereManager.trouver(id));
        return "admin/matiere-form";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("form") Matiere form,
                           BindingResult bindingResult, RedirectAttributes redirect) {
        form.setId(id);
        if (bindingResult.hasErrors()) {
            return "admin/matiere-form";
        }
        matiereManager.enregistrer(form);
        redirect.addFlashAttribute("message", "Matière modifiée avec succès.");
        return "redirect:/admin/matieres";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        matiereManager.supprimer(id);
        redirect.addFlashAttribute("message", "Matière supprimée avec succès.");
        return "redirect:/admin/matieres";
    }

    private int[] construirePages(Page<Matiere> resultat) {
        int[] pages = new int[resultat.getTotalPages()];
        for (int i = 0; i < pages.length; i++) {
            pages[i] = i;
        }
        return pages;
    }
}
