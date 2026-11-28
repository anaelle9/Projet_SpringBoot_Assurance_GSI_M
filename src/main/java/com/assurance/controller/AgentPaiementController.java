package com.assurance.controller;

import com.assurance.model.ModePaiement;
import com.assurance.model.Paiement;
import com.assurance.service.AgentPaiementService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
public class AgentPaiementController {

    private final AgentPaiementService agentPaiementService;

    public AgentPaiementController(AgentPaiementService agentPaiementService) {
        this.agentPaiementService = agentPaiementService;
    }

    @GetMapping("/agent/paiements")
    public String lister(@RequestParam(value = "q", required = false) String q,
                         @RequestParam(value = "filtre", required = false) String filtre,
                         @RequestParam(value = "contratId", required = false) Long contratId,
                         Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("paiements", agentPaiementService.lister(q, filtre));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/agent/paiements";
        }
        model.addAttribute("resume", agentPaiementService.resume());
        model.addAttribute("contrats", agentPaiementService.contratsPayables());
        model.addAttribute("modesPaiement", ModePaiement.values());
        model.addAttribute("q", q != null ? q : "");
        model.addAttribute("filtre", filtre != null ? filtre : "");
        model.addAttribute("contratIdPreselectionne", contratId);
        model.addAttribute("aujourdhui", LocalDate.now());
        return "agent/paiements";
    }

    @PostMapping("/agent/paiements/{id}/encaisser")
    public String encaisser(@PathVariable("id") Long id,
                            @RequestParam(value = "modePaiement", required = false) ModePaiement mode,
                            @RequestParam(value = "retour", required = false) String retour,
                            RedirectAttributes redirectAttributes) {
        try {
            Paiement p = agentPaiementService.encaisser(id, mode);
            redirectAttributes.addFlashAttribute("successMessage", "Paiement " + p.getIdentifiantTransaction()
                    + " enregistré (" + String.format("%.2f", p.getMontant()) + " €).");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:" + retourSur(retour);
    }

    @PostMapping("/agent/paiements/{id}/echec")
    public String marquerEchoue(@PathVariable("id") Long id,
                                @RequestParam(value = "retour", required = false) String retour,
                                RedirectAttributes redirectAttributes) {
        try {
            Paiement p = agentPaiementService.marquerEchoue(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Paiement " + p.getIdentifiantTransaction() + " marqué comme échoué.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:" + retourSur(retour);
    }

    @PostMapping("/agent/paiements/nouveau")
    public String enregistrer(@RequestParam(value = "contratId", required = false) Long contratId,
                              @RequestParam(value = "montant", required = false) Double montant,
                              @RequestParam(value = "dateEcheance", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateEcheance,
                              @RequestParam(value = "modePaiement", required = false) ModePaiement mode,
                              @RequestParam(value = "dejaEncaisse", defaultValue = "false") boolean dejaEncaisse,
                              RedirectAttributes redirectAttributes) {
        try {
            Paiement p = agentPaiementService.enregistrerPaiementManuel(contratId, montant, dateEcheance, mode, dejaEncaisse);
            redirectAttributes.addFlashAttribute("successMessage", "Paiement " + p.getIdentifiantTransaction()
                    + (dejaEncaisse ? " enregistré et encaissé." : " enregistré en attente de règlement."));
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/agent/paiements";
    }

    @PostMapping("/agent/contrats/{id}/echeancier")
    public String genererEcheancier(@PathVariable("id") Long contratId,
                                    @RequestParam(value = "retour", required = false) String retour,
                                    RedirectAttributes redirectAttributes) {
        try {
            int crees = agentPaiementService.genererEcheancier(contratId);
            redirectAttributes.addFlashAttribute("successMessage", crees == 0
                    ? "L'échéancier était déjà complet."
                    : crees + " échéance(s) ajoutée(s) à l'échéancier.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:" + retourSur(retour);
    }

    /** N'autorise que les redirections internes vers l'espace agent (évite les redirections ouvertes). */
    private String retourSur(String retour) {
        if (retour != null && retour.startsWith("/agent/") && !retour.contains("//") && !retour.contains("\\")) {
            return retour;
        }
        return "/agent/paiements";
    }
}
