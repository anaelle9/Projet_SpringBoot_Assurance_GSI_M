package com.assurance.controller;

import com.assurance.service.ClientContratService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ClientContratController {

    private final ClientContratService clientContratService;

    public ClientContratController(ClientContratService clientContratService) {
        this.clientContratService = clientContratService;
    }

    // ===== ESPACE CLIENT =====

    @GetMapping("/client/contrats")
    public String afficherContrats(Authentication auth, Model model) {
        model.addAttribute("contrats", clientContratService.listerContratsClient(auth.getName()));
        return "client/contrats";
    }

    @GetMapping("/client/souscrire")
    public String afficherFormulaireSouscription(Model model) {
        model.addAttribute("typesAssurance", clientContratService.listerOffresDisponibles());
        return "client/souscrire";
    }

    @PostMapping("/client/souscrire")
    public String traiterSouscription(@RequestParam("typeAssuranceId") Long typeAssuranceId,
                                      @RequestParam(value = "dureeMois", defaultValue = "12") int dureeMois,
                                      Authentication auth,
                                      RedirectAttributes redirectAttributes) {
        try {
            clientContratService.souscrireContrat(auth.getName(), typeAssuranceId, dureeMois);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Votre demande de souscription a bien été enregistrée. Votre contrat est en attente de validation.");
            return "redirect:/client/contrats";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/client/souscrire";
        }
    }

    @PostMapping("/client/contrats/resilier")
    public String resilierContrat(@RequestParam("contratId") Long contratId,
                                  Authentication auth,
                                  RedirectAttributes redirectAttributes) {
        try {
            clientContratService.resilierContrat(auth.getName(), contratId);
            redirectAttributes.addFlashAttribute("successMessage", "Votre contrat a bien été résilié.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/client/contrats";
    }

    @PostMapping("/client/contrats/renouveler")
    public String renouvelerContrat(@RequestParam("contratId") Long contratId,
                                    Authentication auth,
                                    RedirectAttributes redirectAttributes) {
        try {
            clientContratService.renouvelerContratClient(auth.getName(), contratId);
            redirectAttributes.addFlashAttribute("successMessage", "Votre contrat a bien été renouvelé pour 1 an.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/client/contrats";
    }

    // ===== ESPACE AGENT & ADMIN =====

    @GetMapping("/agent/contrats")
    public String gestionContratsAgent(@RequestParam(value = "q", required = false) String q, Model model) {
        model.addAttribute("contrats", clientContratService.rechercherContrats(q));
        model.addAttribute("toutesGaranties", clientContratService.listerToutesGaranties());
        model.addAttribute("q", q != null ? q : "");
        return "agent/gestion-contrats";
    }

    @PostMapping("/agent/contrats")
    public String actionContratAgent(@RequestParam("contratId") Long contratId,
                                     @RequestParam("action") String action,
                                     @RequestParam(value = "garantieId", required = false) Long garantieId,
                                     RedirectAttributes redirectAttributes) {
        try {
            clientContratService.executerActionAgent(contratId, action, garantieId);
            redirectAttributes.addFlashAttribute("successMessage", "Le contrat a été mis à jour avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/agent/contrats";
    }
}