package com.ensam.gestionabsence.web.admin;

import com.ensam.gestionabsence.service.AffectationService;
import com.ensam.gestionabsence.service.ClasseService;
import com.ensam.gestionabsence.service.EnseignantService;
import com.ensam.gestionabsence.service.MatiereService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/affectations")
public class AffectationController {

    @Autowired
    private AffectationService affectationManager;
    @Autowired
    private EnseignantService enseignantManager;
    @Autowired
    private ClasseService classeManager;
    @Autowired
    private MatiereService matiereManager;

    @GetMapping
    public String lister(Model model) {
        model.addAttribute("items", affectationManager.lister());
        model.addAttribute("enseignants", enseignantManager.rechercher("", 0, 100).getContent());
        model.addAttribute("classes", classeManager.lister());
        model.addAttribute("matieres", matiereManager.lister());
        return "admin/affectations";
    }

    @PostMapping("/creer")
    public String creer(@RequestParam(name = "enseignantId") Long enseignantId,
                        @RequestParam(name = "classeId") Long classeId,
                        @RequestParam(name = "matiereId") Long matiereId,
                        RedirectAttributes redirect) {
        affectationManager.creer(enseignantId, classeId, matiereId);
        redirect.addFlashAttribute("message", "Affectation créée avec succès.");
        return "redirect:/admin/affectations";
    }

    @PostMapping("/supprimer")
    public String supprimer(@RequestParam(name = "id") Long id, RedirectAttributes redirect) {
        affectationManager.supprimer(id);
        redirect.addFlashAttribute("message", "Affectation supprimée avec succès.");
        return "redirect:/admin/affectations";
    }
}
