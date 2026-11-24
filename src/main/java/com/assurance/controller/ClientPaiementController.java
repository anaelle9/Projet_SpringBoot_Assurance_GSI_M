package com.assurance.controller;

import com.assurance.model.ModePaiement;
import com.assurance.service.PaiementService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/client")
public class ClientPaiementController {

    private final PaiementService paiementService;

    public ClientPaiementController(PaiementService paiementService) {
        this.paiementService = paiementService;
    }

    @GetMapping("/paiements")
    public String afficherPaiements(@RequestParam(value = "filtre", required = false) String filtre,
                                    Authentication auth,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("paiements", paiementService.listerPaiementsClient(auth.getName(), filtre));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/client/paiements";
        }
        model.addAttribute("resume", paiementService.calculerResume(auth.getName()));
        model.addAttribute("filtre", filtre != null ? filtre : "");
        model.addAttribute("modesPaiement", ModePaiement.values());
        model.addAttribute("aujourdhui", LocalDate.now());
        return "client/paiements";
    }

    @PostMapping("/paiements/{id}/payer")
    public String payer(@PathVariable("id") Long id,
                        @RequestParam(value = "modePaiement", required = false) ModePaiement modePaiement,
                        Authentication auth,
                        RedirectAttributes redirectAttributes) {
        try {
            var paiement = paiementService.payerEcheance(auth.getName(), id, modePaiement);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Paiement " + paiement.getIdentifiantTransaction() + " réglé. Votre quittance est disponible.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/client/paiements";
    }

    @GetMapping("/quittance/{id}")
    public String afficherQuittance(@PathVariable("id") Long id,
                                    Authentication auth,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("paiement", paiementService.getQuittance(auth.getName(), id));
            model.addAttribute("dateEmission", LocalDate.now());
            return "client/quittance";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/client/paiements";
        }
    }
}
