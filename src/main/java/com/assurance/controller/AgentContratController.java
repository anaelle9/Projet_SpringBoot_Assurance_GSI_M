package com.assurance.controller;

import com.assurance.model.Contrat;
import com.assurance.service.AgentContratService;
import com.assurance.service.AgentContratService.ContratForm;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

/** Création et modification d'un contrat par un agent (la liste reste dans ClientContratController). */
@Controller
@RequestMapping("/agent/contrats")
public class AgentContratController {

    private final AgentContratService agentContratService;

    public AgentContratController(AgentContratService agentContratService) {
        this.agentContratService = agentContratService;
    }

    @GetMapping("/nouveau")
    public String formulaireCreation(@RequestParam(value = "clientId", required = false) Long clientId, Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", ContratForm.nouveau(clientId));
        }
        remplirListes(model);
        model.addAttribute("contrat", null);
        return "agent/contrat-form";
    }

    @PostMapping("/nouveau")
    public String creer(@RequestParam(value = "clientId", required = false) Long clientId,
                        @RequestParam(value = "typeAssuranceId", required = false) Long typeAssuranceId,
                        @RequestParam(value = "dateDebut", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
                        @RequestParam(value = "dateFin", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
                        @RequestParam(value = "prime", required = false) Double prime,
                        @RequestParam(value = "garantieIds", required = false) List<Long> garantieIds,
                        @RequestParam(value = "activer", defaultValue = "false") boolean activer,
                        RedirectAttributes redirectAttributes) {
        ContratForm form = new ContratForm(clientId, typeAssuranceId, dateDebut, dateFin, prime,
                garantieIds != null ? garantieIds : List.of(), activer);
        try {
            Contrat c = agentContratService.creer(form);
            redirectAttributes.addFlashAttribute("successMessage", "Contrat " + c.getNumeroContrat() + " créé"
                    + (activer ? " et activé : son échéancier mensuel a été généré." : " (en attente d'activation)."));
            return "redirect:/agent/clients/" + c.getClient().getId();
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("form", form);
            return "redirect:/agent/contrats/nouveau";
        }
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Contrat contrat = agentContratService.trouver(id);
            if (!model.containsAttribute("form")) {
                model.addAttribute("form", ContratForm.depuis(contrat));
            }
            model.addAttribute("contrat", contrat);
            remplirListes(model);
            return "agent/contrat-form";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/agent/contrats";
        }
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable("id") Long id,
                           @RequestParam(value = "typeAssuranceId", required = false) Long typeAssuranceId,
                           @RequestParam(value = "dateDebut", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
                           @RequestParam(value = "dateFin", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
                           @RequestParam(value = "prime", required = false) Double prime,
                           @RequestParam(value = "garantieIds", required = false) List<Long> garantieIds,
                           RedirectAttributes redirectAttributes) {
        ContratForm form = new ContratForm(null, typeAssuranceId, dateDebut, dateFin, prime,
                garantieIds != null ? garantieIds : List.of(), false);
        try {
            Contrat c = agentContratService.modifier(id, form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Contrat " + c.getNumeroContrat() + " mis à jour (échéancier recalculé si nécessaire).");
            return "redirect:/agent/clients/" + c.getClient().getId();
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("form", form);
            return "redirect:/agent/contrats/" + id + "/modifier";
        }
    }

    private void remplirListes(Model model) {
        model.addAttribute("clients", agentContratService.listerClients());
        model.addAttribute("types", agentContratService.listerTypes());
        model.addAttribute("garanties", agentContratService.listerGaranties());
    }
}
