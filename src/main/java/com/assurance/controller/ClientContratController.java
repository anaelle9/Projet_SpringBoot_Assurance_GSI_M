package com.assurance.controller;

import com.assurance.service.ClientContratService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/client")
public class ClientContratController {

    private final ClientContratService clientContratService;

    public ClientContratController(ClientContratService clientContratService) {
        this.clientContratService = clientContratService;
    }

    @GetMapping("/contrats")
    public String afficherContrats(Authentication auth, Model model) {
        model.addAttribute("contrats", clientContratService.listerContratsClient(auth.getName()));
        return "client/contrats";
    }

    @GetMapping("/souscrire")
    public String afficherFormulaireSouscription(Model model) {
        model.addAttribute("typesAssurance", clientContratService.listerOffresDisponibles());
        return "client/souscrire";
    }

    @PostMapping("/souscrire")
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

    @PostMapping("/contrats/resilier")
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
}