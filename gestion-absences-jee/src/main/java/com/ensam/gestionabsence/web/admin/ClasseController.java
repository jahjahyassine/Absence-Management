package com.ensam.gestionabsence.web.admin;

import com.ensam.gestionabsence.dao.entities.Classe;
import com.ensam.gestionabsence.service.ClasseService;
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
@RequestMapping("/admin/classes")
public class ClasseController {

    @Autowired
    private ClasseService classeManager;

    @GetMapping
    public String lister(Model model,
                         @RequestParam(name = "page", defaultValue = "0") int page,
                         @RequestParam(name = "taille", defaultValue = "6") int taille,
                         @RequestParam(name = "search", defaultValue = "") String keyword) {
        Page<Classe> resultat = classeManager.rechercher(keyword, page, taille);
        model.addAttribute("items", resultat.getContent());
        model.addAttribute("pages", construirePages(resultat));
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
        return "admin/classes";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("form", new Classe());
        return "admin/classe-form";
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute("form") Classe form,
                        BindingResult bindingResult, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return "admin/classe-form";
        }
        classeManager.enregistrer(form);
        redirect.addFlashAttribute("message", "Classe créée avec succès.");
        return "redirect:/admin/classes";
    }

    @GetMapping("/{id}/modifier")
    public String modifierForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", classeManager.trouver(id));
        return "admin/classe-form";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("form") Classe form,
                           BindingResult bindingResult, RedirectAttributes redirect) {
        form.setId(id);
        if (bindingResult.hasErrors()) {
            return "admin/classe-form";
        }
        classeManager.enregistrer(form);
        redirect.addFlashAttribute("message", "Classe modifiée avec succès.");
        return "redirect:/admin/classes";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        classeManager.supprimer(id);
        redirect.addFlashAttribute("message", "Classe supprimée avec succès.");
        return "redirect:/admin/classes";
    }

    private int[] construirePages(Page<Classe> resultat) {
        int[] pages = new int[resultat.getTotalPages()];
        for (int i = 0; i < pages.length; i++) {
            pages[i] = i;
        }
        return pages;
    }
}
