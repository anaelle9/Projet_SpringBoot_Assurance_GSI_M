
package com.assurance.controller;

import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.assurance.service.RemboursementService;

@Controller
public class RemboursementController {

    private final RemboursementService remboursementService;

    public RemboursementController(
            RemboursementService remboursementService) {

        this.remboursementService = remboursementService;
    }

    // Afficher la page de gestion des remboursements.
    @GetMapping("/agent/remboursements")
    public String afficherRemboursements(Model model) {

        model.addAttribute(
            "sinistresAcceptes",
            remboursementService.listerSinistresARembourser()
        );

        model.addAttribute(
            "remboursements",
            remboursementService.listerRemboursements()
        );

        return "agent/remboursements";
    }

    // Creer un remboursement pour un sinistre accepte.
    @PostMapping("/agent/remboursements/creer")
    public String creerRemboursement(
            @RequestParam("sinistreId") Long sinistreId,
            @RequestParam("montant") BigDecimal montant,
            RedirectAttributes redirectAttributes) {

        try {

            remboursementService.creerRemboursement(
                sinistreId,
                montant
            );

            redirectAttributes.addFlashAttribute(
                "successMessage",
                "Le remboursement a ete cree avec succes."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                "errorMessage",
                e.getMessage()
            );
        }

        return "redirect:/agent/remboursements";
    }

    // Confirmer manuellement le versement.
    @PostMapping("/agent/remboursements/verser")
    public String confirmerVersement(
            @RequestParam("remboursementId") Long remboursementId,
            RedirectAttributes redirectAttributes) {

        try {

            remboursementService.confirmerVersement(
                remboursementId
            );

            redirectAttributes.addFlashAttribute(
                "successMessage",
                "Versement confirme. Le sinistre est indemnise."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                "errorMessage",
                e.getMessage()
            );
        }

        return "redirect:/agent/remboursements";
    }
}
