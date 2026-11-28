package com.ensam.gestionabsence.web.etudiant;

import com.ensam.gestionabsence.dao.entities.Justificatif;
import com.ensam.gestionabsence.dao.enums.StatutJustificatif;
import com.ensam.gestionabsence.dto.JustificatifForm;
import com.ensam.gestionabsence.service.AbsenceService;
import com.ensam.gestionabsence.service.JustificatifService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/etudiant/justificatifs")
public class JustificatifController {

    @Autowired
    private JustificatifService justificatifManager;
    @Autowired
    private AbsenceService absenceManager;

    @GetMapping
    public String lister(Model model, Principal principal) {
        List<Justificatif> justificatifs = justificatifManager.listerPourEtudiant(principal.getName());
        Map<Long, Boolean> justificatifsActifs = new LinkedHashMap<Long, Boolean>();
        for (Justificatif j : justificatifs) {
            if (j.getStatut() == StatutJustificatif.EN_ATTENTE
                    || j.getStatut() == StatutJustificatif.ACCEPTE) {
                justificatifsActifs.put(j.getAbsence().getId(), Boolean.TRUE);
            }
        }
        model.addAttribute("items", justificatifs);
        model.addAttribute("justificatifsActifs", justificatifsActifs);
        return "etudiant/justificatifs";
    }

    @GetMapping("/nouveau")
    public String nouveau(@RequestParam(name = "absenceId") Long absenceId,
                          Model model, Principal principal) {
        JustificatifForm form = new JustificatifForm();
        form.setAbsenceId(absenceId);
        model.addAttribute("form", form);
        model.addAttribute("absence", absenceManager.trouver(absenceId, principal.getName()));
        return "etudiant/justificatif-form";
    }

    @PostMapping("/nouveau")
    public String soumettre(@Valid @ModelAttribute("form") JustificatifForm form,
                            BindingResult bindingResult, Model model,
                            Principal principal, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            ajouterAbsence(model, form.getAbsenceId(), principal.getName());
            return "etudiant/justificatif-form";
        }
        justificatifManager.soumettre(principal.getName(), form);
        redirect.addFlashAttribute("message", "Justificatif soumis avec succès.");
        return "redirect:/etudiant/justificatifs";
    }

    @GetMapping("/{id}/fichier")
    public ResponseEntity<Resource> fichier(@PathVariable Long id, Principal principal) {
        Resource fichier = justificatifManager.chargerFichier(id, principal.getName());
        String nom = fichier.getFilename() == null ? "justificatif" : fichier.getFilename();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nom + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(fichier);
    }

    private void ajouterAbsence(Model model, Long absenceId, String email) {
        if (absenceId != null) {
            model.addAttribute("absence", absenceManager.trouver(absenceId, email));
        }
    }
}
