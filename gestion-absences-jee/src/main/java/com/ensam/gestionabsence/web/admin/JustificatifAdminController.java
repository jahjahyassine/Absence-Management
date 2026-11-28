package com.ensam.gestionabsence.web.admin;

import com.ensam.gestionabsence.dao.enums.StatutJustificatif;
import com.ensam.gestionabsence.service.JustificatifService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/admin/justificatifs")
public class JustificatifAdminController {

    @Autowired
    private JustificatifService justificatifManager;

    @GetMapping
    public String lister(Model model,
                         @RequestParam(name = "statut", required = false) StatutJustificatif statut) {
        model.addAttribute("items", justificatifManager.listerPourAdmin(statut));
        model.addAttribute("statut", statut);
        return "admin/justificatifs";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("item", justificatifManager.trouver(id));
        return "admin/justificatif-detail";
    }

    @PostMapping("/{id}/decision")
    public String decider(@PathVariable Long id,
                          @RequestParam(name = "accepte") boolean accepte,
                          @RequestParam(name = "commentaire", defaultValue = "") String commentaire,
                          Principal principal, RedirectAttributes redirect) {
        // RG09 : l'administrateur accepte ou refuse un justificatif en attente
        justificatifManager.traiter(id, accepte, commentaire, principal.getName());
        redirect.addFlashAttribute("message", accepte ? "Justificatif accepté." : "Justificatif refusé.");
        return "redirect:/admin/justificatifs";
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
}
