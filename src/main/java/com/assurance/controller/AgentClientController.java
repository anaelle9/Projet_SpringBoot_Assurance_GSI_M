package com.assurance.controller;

import com.assurance.model.ModePaiement;
import com.assurance.service.AgentClientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/agent/clients")
public class AgentClientController {

    private final AgentClientService agentClientService;

    public AgentClientController(AgentClientService agentClientService) {
        this.agentClientService = agentClientService;
    }

    @GetMapping
    public String lister(@RequestParam(value = "q", required = false) String q, Model model) {
        model.addAttribute("clients", agentClientService.lister(q));
        model.addAttribute("q", q != null ? q : "");
        return "agent/clients";
    }

    @GetMapping("/{id}")
    public String fiche(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("fiche", agentClientService.fiche(id));
            model.addAttribute("aujourdhui", LocalDate.now());
            model.addAttribute("modesPaiement", ModePaiement.values());
            return "agent/client-fiche";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/agent/clients";
        }
    }
}
