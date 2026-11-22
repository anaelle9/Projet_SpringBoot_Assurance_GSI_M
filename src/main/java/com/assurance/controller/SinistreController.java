
package com.assurance.controller;

import com.assurance.model.TypeSinistre;
import com.assurance.service.SinistreService;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SinistreController {

    private final SinistreService sinistreService;

    // Spring injecte automatiquement le service.
    public SinistreController(SinistreService sinistreService) {
        this.sinistreService = sinistreService;
    }

    // Afficher les sinistres du client connecte.
    @GetMapping("/client/sinistres")
    public String afficherSinistres(Authentication authentication,
                                   Model model) {

        String email = authentication.getName();

        // Recuperer uniquement les informations du client.
        model.addAttribute(
            "sinistres",
            sinistreService.listerSinistresClient(email)
        );

        // Les contrats serviront dans la liste deroulante.
        model.addAttribute(
            "contrats",
            sinistreService.listerContratsClient(email)
        );

        // Fournir les types de sinistres possibles.
        model.addAttribute("typesSinistre", TypeSinistre.values());

        // Utilise pour limiter le calendrier a aujourd'hui.
        model.addAttribute("dateAujourdhui", LocalDate.now());

        return "client/sinistres-client";
    }

    // Recevoir le formulaire de declaration.
    @PostMapping("/client/sinistres/declarer")
    public String declarerSinistre(
            @RequestParam("contratId") Long contratId,

            @RequestParam("dateSurvenance")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateSurvenance,

            @RequestParam("typeSinistre") TypeSinistre typeSinistre,

            @RequestParam("description") String description,

            @RequestParam(value = "montantEstime", required = false)
            Double montantEstime,

            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            // La logique metier reste dans SinistreService.
            sinistreService.declarerSinistre(
                authentication.getName(),
                contratId,
                dateSurvenance,
                typeSinistre,
                description,
                montantEstime
            );

            // Message affiche apres enregistrement.
            redirectAttributes.addFlashAttribute(
                "successMessage",
                "Votre sinistre a bien ete declare."
            );

        } catch (IllegalArgumentException e) {

            // Afficher l'erreur puis revenir au formulaire.
            redirectAttributes.addFlashAttribute(
                "errorMessage",
                e.getMessage()
            );
        }

        return "redirect:/client/sinistres";
    }
}
