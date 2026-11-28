package com.ensam.gestionabsence.web.admin;

import com.ensam.gestionabsence.dao.entities.Etudiant;
import com.ensam.gestionabsence.dto.EtudiantForm;
import com.ensam.gestionabsence.service.AbsenceService;
import com.ensam.gestionabsence.service.ClasseService;
import com.ensam.gestionabsence.service.EtudiantService;
import com.ensam.gestionabsence.service.StatistiqueService;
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
@RequestMapping("/admin/etudiants")
public class EtudiantController {

    @Autowired
    private EtudiantService etudiantManager;
    @Autowired
    private ClasseService classeManager;
    @Autowired
    private AbsenceService absenceManager;
    @Autowired
    private StatistiqueService statistiqueManager;

    @GetMapping
    public String lister(Model model,
                         @RequestParam(name = "page", defaultValue = "0") int page,
                         @RequestParam(name = "taille", defaultValue = "6") int taille,
                         @RequestParam(name = "search", defaultValue = "") String keyword,
                         @RequestParam(name = "classeId", required = false) Long classeId) {
        Page<Etudiant> resultat = etudiantManager.rechercher(keyword, classeId, page, taille);
        model.addAttribute("items", resultat.getContent());
        model.addAttribute("pages", construirePages(resultat));
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
        model.addAttribute("classeId", classeId);
        model.addAttribute("classes", classeManager.lister());
        return "admin/etudiants";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("form", new EtudiantForm());
        ajouterClasses(model);
        return "admin/etudiant-form";
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute("form") EtudiantForm form,
                        BindingResult bindingResult, Model model,
                        RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            ajouterClasses(model);
            return "admin/etudiant-form";
        }
        etudiantManager.creer(form);
        redirect.addFlashAttribute("message", "Étudiant créé avec succès.");
        return "redirect:/admin/etudiants";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Etudiant etudiant = etudiantManager.trouver(id);
        String email = etudiant.getUtilisateur().getEmail();
        model.addAttribute("item", etudiant);
        model.addAttribute("absences",
                absenceManager.listerPourEtudiant(email, null, null, null, 0, 100).getContent());
        model.addAttribute("stats", statistiqueManager.pourEtudiant(email));
        return "admin/etudiant-detail";
    }

    @GetMapping("/{id}/modifier")
    public String modifierForm(@PathVariable Long id, Model model) {
        Etudiant etudiant = etudiantManager.trouver(id);
        model.addAttribute("form", versForm(etudiant));
        model.addAttribute("id", id);
        ajouterClasses(model);
        return "admin/etudiant-form";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("form") EtudiantForm form,
                           BindingResult bindingResult, Model model,
                           RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("id", id);
            ajouterClasses(model);
            return "admin/etudiant-form";
        }
        etudiantManager.modifier(id, form);
        redirect.addFlashAttribute("message", "Étudiant modifié avec succès.");
        return "redirect:/admin/etudiants";
    }

    @PostMapping("/{id}/actif")
    public String basculerActif(@PathVariable Long id, RedirectAttributes redirect) {
        etudiantManager.basculerActif(id);
        redirect.addFlashAttribute("message", "Statut du compte mis à jour.");
        return "redirect:/admin/etudiants";
    }

    private void ajouterClasses(Model model) {
        model.addAttribute("classes", classeManager.lister());
    }

    private int[] construirePages(Page<Etudiant> resultat) {
        int[] pages = new int[resultat.getTotalPages()];
        for (int i = 0; i < pages.length; i++) {
            pages[i] = i;
        }
        return pages;
    }

    private EtudiantForm versForm(Etudiant etudiant) {
        EtudiantForm form = new EtudiantForm();
        form.setNom(etudiant.getUtilisateur().getNom());
        form.setPrenom(etudiant.getUtilisateur().getPrenom());
        form.setEmail(etudiant.getUtilisateur().getEmail());
        form.setNumeroInscription(etudiant.getNumeroInscription());
        form.setDateInscription(etudiant.getDateInscription());
        form.setClasseId(etudiant.getClasse().getId());
        return form;
    }
}
