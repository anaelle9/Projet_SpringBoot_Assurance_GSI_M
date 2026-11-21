package com.assurance.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.assurance.model.Role;
import com.assurance.service.AdminUtilisateurService;
import com.assurance.service.AdminUtilisateurService.UtilisateurForm;

@Controller
@RequestMapping("/admin/utilisateurs")
public class AdminController {

    private static final String LISTE = "redirect:/admin/utilisateurs";

    private final AdminUtilisateurService service;

    public AdminController(AdminUtilisateurService service) {
        this.service = service;
    }

    // Affiche la liste, le formulaire de création et, si ?edit=id, le formulaire de modification
    @GetMapping
    public String liste(@RequestParam(required = false) Long edit, Model model) {
        model.addAttribute("utilisateurs", service.listerTous());
        model.addAttribute("roles", Role.values());
        if (!model.containsAttribute("formulaire")) {
            model.addAttribute("formulaire", UtilisateurForm.vide());
        }
        if (edit != null) {
            service.trouver(edit).ifPresent(u -> {
                model.addAttribute("editionId", u.getId());
                model.addAttribute("formulaireEdition", service.versForm(u));
            });
        }
        return "admin/utilisateurs";
    }

    @PostMapping("/creer")
    public String creer(@ModelAttribute("formulaire") UtilisateurForm formulaire, RedirectAttributes ra) {
        try {
            service.creer(formulaire);
            ra.addFlashAttribute("successMessage", "Le compte a bien été créé.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
            ra.addFlashAttribute("formulaire", formulaire.sansMotDePasse());
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("errorMessage", "Cet email ou ce matricule est déjà utilisé.");
            ra.addFlashAttribute("formulaire", formulaire.sansMotDePasse());
        }
        return LISTE;
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id,
                           @ModelAttribute("formulaire") UtilisateurForm formulaire,
                           Authentication auth,
                           RedirectAttributes ra) {
        try {
            service.modifier(id, formulaire, auth.getName());
            ra.addFlashAttribute("successMessage", "Le compte a bien été modifié.");
            return LISTE;
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("errorMessage", "Cet email ou ce matricule est déjà utilisé.");
        }
        return LISTE + "?edit=" + id;
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        try {
            service.supprimer(id, auth.getName());
            ra.addFlashAttribute("successMessage", "Le compte a bien été supprimé.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("errorMessage",
                    "Suppression impossible : ce compte est lié à des sinistres ou à d'autres données.");
        }
        return LISTE;
    }
}
