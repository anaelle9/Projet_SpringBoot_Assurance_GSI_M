package com.assurance.controller;

import com.assurance.service.AgentGarantieService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/agent/garanties")
public class AgentGarantieController {

    private final AgentGarantieService agentGarantieService;

    public AgentGarantieController(AgentGarantieService agentGarantieService) {
        this.agentGarantieService = agentGarantieService;
    }

    @GetMapping
    public String lister(@RequestParam(value = "edit", required = false) Long editId, Model model) {
        model.addAttribute("lignes", agentGarantieService.lister());
        model.addAttribute("editId", editId);
        return "agent/garanties";
    }

    @PostMapping("/creer")
    public String creer(@RequestParam(value = "nom", required = false) String nom,
                        @RequestParam(value = "description", required = false) String description,
                        @RequestParam(value = "montantPlafond", required = false) Double montantPlafond,
                        RedirectAttributes redirectAttributes) {
        try {
            agentGarantieService.creer(nom, description, montantPlafond);
            redirectAttributes.addFlashAttribute("successMessage", "Garantie « " + nom.trim() + " » créée.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/agent/garanties";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable("id") Long id,
                           @RequestParam(value = "nom", required = false) String nom,
                           @RequestParam(value = "description", required = false) String description,
                           @RequestParam(value = "montantPlafond", required = false) Double montantPlafond,
                           RedirectAttributes redirectAttributes) {
        try {
            agentGarantieService.modifier(id, nom, description, montantPlafond);
            redirectAttributes.addFlashAttribute("successMessage", "Garantie « " + nom.trim() + " » modifiée.");
            return "redirect:/agent/garanties";
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/agent/garanties?edit=" + id;
        }
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            String nom = agentGarantieService.supprimer(id);
            redirectAttributes.addFlashAttribute("successMessage", "Garantie « " + nom + " » supprimée.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/agent/garanties";
    }
}
