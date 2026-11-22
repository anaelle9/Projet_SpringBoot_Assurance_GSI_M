
package com.assurance.controller;

import com.assurance.service.AgentSinistreService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AgentSinistreController {

    private final AgentSinistreService agentSinistreService;

    public AgentSinistreController(
            AgentSinistreService agentSinistreService) {

        this.agentSinistreService = agentSinistreService;
    }

    // Afficher tous les dossiers de sinistres.
    @GetMapping("/agent/sinistres")
    public String afficherSinistres(Model model) {

        model.addAttribute(
            "sinistres",
            agentSinistreService.listerTousLesSinistres()
        );

        return "agent/sinistres-agent";
    }

    // Modifier le statut d'un sinistre.
    @PostMapping("/agent/sinistres/traiter")
    public String traiterSinistre(
            @RequestParam("sinistreId") Long sinistreId,
            @RequestParam("action") String action,
            @RequestParam(value = "commentaire", required = false)
                String commentaire,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            agentSinistreService.traiterSinistre(
                authentication.getName(),
                sinistreId,
                action,
                commentaire
            );

            redirectAttributes.addFlashAttribute(
                "successMessage",
                "Le sinistre a bien ete mis a jour."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                "errorMessage",
                e.getMessage()
            );
        }

        return "redirect:/agent/sinistres";
    }
}
