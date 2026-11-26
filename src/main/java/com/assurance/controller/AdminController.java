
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

    // Affiche la liste des utilisateurs et les formulaires.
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

    // CREATION D'UN UTILISATEUR

    @PostMapping("/creer")
    public String creer(
            @ModelAttribute("formulaire") UtilisateurForm formulaire,
            RedirectAttributes ra) {

        try {
            service.creer(formulaire);
            ra.addFlashAttribute("successMessage",
                    "Le compte a bien été créé.");

        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
            ra.addFlashAttribute("formulaire",
                    formulaire.sansMotDePasse());

        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("errorMessage",
                    "Cet email ou ce matricule est déjà utilisé.");
            ra.addFlashAttribute("formulaire",
                    formulaire.sansMotDePasse());
        }

        return LISTE;
    }

    // MODIFICATION D'UN UTILISATEUR

    @PostMapping("/{id}/modifier")
    public String modifier(
            @PathVariable Long id,
            @ModelAttribute("formulaire") UtilisateurForm formulaire,
            Authentication auth,
            RedirectAttributes ra) {

        try {
            service.modifier(id, formulaire, auth.getName());
            ra.addFlashAttribute("successMessage",
                    "Le compte a bien été modifié.");
            return LISTE;

        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());

        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("errorMessage",
                    "Cet email ou ce matricule est déjà utilisé.");
        }

        return LISTE + "?edit=" + id;
    }

    // SUPPRESSION D'UN UTILISATEUR

    @PostMapping("/{id}/supprimer")
    public String supprimer(
            @PathVariable Long id,
            Authentication auth,
            RedirectAttributes ra) {

        try {
            service.supprimer(id, auth.getName());
            ra.addFlashAttribute("successMessage",
                    "Le compte a bien été supprimé.");

        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());

        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("errorMessage",
                    "Suppression impossible : ce compte est lié à des sinistres ou à d'autres données.");
        }

        return LISTE;
    }

    // =====================================================
    // NOUVEAU : DESACTIVATION D'UN COMPTE
    // =====================================================

    @PostMapping("/{id}/desactiver")
    public String desactiver(
            @PathVariable Long id,
            Authentication auth,
            RedirectAttributes ra) {

        try {
            // On demande au service de désactiver le compte.
            // L'email connecté permet d'empêcher un administrateur
            // de désactiver son propre compte.
            service.desactiver(id, auth.getName());

            ra.addFlashAttribute("successMessage",
                    "Le compte a bien été désactivé.");

        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }

        // Retour à la liste des utilisateurs.
        return LISTE;
    }

    // =====================================================
    // NOUVEAU : REACTIVATION D'UN COMPTE
    // =====================================================

    @PostMapping("/{id}/reactiver")
    public String reactiver(
            @PathVariable Long id,
            RedirectAttributes ra) {

        try {
            // On demande au service de réactiver le compte.
            service.reactiver(id);

            ra.addFlashAttribute("successMessage",
                    "Le compte a bien été réactivé.");

        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }

        return LISTE;
    }
}
