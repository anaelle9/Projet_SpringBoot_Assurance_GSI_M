
package com.assurance.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.assurance.model.Garantie;
import com.assurance.model.TypeAssurance;
import com.assurance.service.AdminAssuranceService;

/**
 * Controller d'administration des assurances et garanties.
 *
 * Il gere les requetes HTTP et appelle le service
 * pour effectuer les operations en base de donnees.
 *
 * Toutes les URL commencent par /admin/assurances.
 */
@Controller
@RequestMapping("/admin/assurances")
public class AdminAssuranceController {

    private static final String RETOUR =
            "redirect:/admin/assurances";

    private final AdminAssuranceService service;

    // Injection du service par Spring.
    public AdminAssuranceController(AdminAssuranceService service) {
        this.service = service;
    }

    // ==================================================
    // 1. AFFICHER LA PAGE D'ADMINISTRATION
    // ==================================================

    @GetMapping
    public String afficher(
            @RequestParam(required = false) Long editAssurance,
            @RequestParam(required = false) Long editGarantie,
            Model model) {

        // On recupere les donnees depuis MySQL.
        List<TypeAssurance> assurances =
                service.listerAssurances();

        List<Garantie> garanties =
                service.listerGaranties();

        // On transmet les listes a Thymeleaf.
        model.addAttribute("assurances", assurances);
        model.addAttribute("garanties", garanties);

        // Si un ID d'assurance est indique dans l'URL,
        // on prepare son formulaire de modification.
        if (editAssurance != null) {
            assurances.stream()
                    .filter(a -> a.getId().equals(editAssurance))
                    .findFirst()
                    .ifPresent(a -> model.addAttribute(
                            "assuranceEnEdition", a));
        }

        // Meme principe pour modifier une garantie.
        if (editGarantie != null) {
            garanties.stream()
                    .filter(g -> g.getId().equals(editGarantie))
                    .findFirst()
                    .ifPresent(g -> model.addAttribute(
                            "garantieEnEdition", g));
        }

        // Chemin : templates/admin/assurances.html
        return "admin/assurances";
    }

    // ==================================================
    // 2. CREER UN TYPE D'ASSURANCE
    // ==================================================

    @PostMapping("/creer")
    public String creerAssurance(
            @RequestParam String nom,
            @RequestParam(required = false) String description,
            @RequestParam String prixDeBase,
            RedirectAttributes ra) {

        try {
            // Conversion du montant saisi dans le formulaire.
            Double prix = convertirMontant(prixDeBase);

            // Le service verifie les donnees et enregistre.
            service.creerAssurance(nom, description, prix);

            ra.addFlashAttribute("successMessage",
                    "Le type d'assurance a bien ete cree.");

        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage",
                    e.getMessage());
        }

        return RETOUR;
    }

    // ==================================================
    // 3. MODIFIER UN TYPE D'ASSURANCE
    // ==================================================

    @PostMapping("/{id}/modifier")
    public String modifierAssurance(
            @PathVariable Long id,
            @RequestParam String nom,
            @RequestParam(required = false) String description,
            @RequestParam String prixDeBase,
            RedirectAttributes ra) {

        try {
            Double prix = convertirMontant(prixDeBase);

            service.modifierAssurance(
                    id, nom, description, prix);

            ra.addFlashAttribute("successMessage",
                    "Le type d'assurance a bien ete modifie.");

            return RETOUR;

        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage",
                    e.getMessage());
        }

        // En cas d'erreur, on rouvre le formulaire.
        return RETOUR + "?editAssurance=" + id;
    }

    // ==================================================
    // 4. CREER UNE GARANTIE
    // ==================================================

    @PostMapping("/garanties/creer")
    public String creerGarantie(
            @RequestParam String nom,
            @RequestParam(required = false) String description,
            @RequestParam String montantPlafond,
            RedirectAttributes ra) {

        try {
            Double plafond = convertirMontant(montantPlafond);

            service.creerGarantie(
                    nom, description, plafond);

            ra.addFlashAttribute("successMessage",
                    "La garantie a bien ete creee.");

        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage",
                    e.getMessage());
        }

        return RETOUR;
    }

    // ==================================================
    // 5. MODIFIER UNE GARANTIE ET SON PLAFOND
    // ==================================================

    @PostMapping("/garanties/{id}/modifier")
    public String modifierGarantie(
            @PathVariable Long id,
            @RequestParam String nom,
            @RequestParam(required = false) String description,
            @RequestParam String montantPlafond,
            RedirectAttributes ra) {

        try {
            Double plafond = convertirMontant(montantPlafond);

            service.modifierGarantie(
                    id, nom, description, plafond);

            ra.addFlashAttribute("successMessage",
                    "La garantie et son plafond ont bien ete modifies.");

            return RETOUR;

        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage",
                    e.getMessage());
        }

        return RETOUR + "?editGarantie=" + id;
    }

    // ==================================================
    // 6. ASSOCIER UNE GARANTIE A UNE ASSURANCE
    // ==================================================

    @PostMapping("/{assuranceId}/garanties/ajouter")
    public String ajouterGarantie(
            @PathVariable Long assuranceId,
            @RequestParam Long garantieId,
            RedirectAttributes ra) {

        try {
            // Cree l'association dans la table
            // type_assurance_garanties.
            service.ajouterGarantie(
                    assuranceId, garantieId);

            ra.addFlashAttribute("successMessage",
                    "La garantie a bien ete associee a l'assurance.");

        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage",
                    e.getMessage());
        }

        return RETOUR;
    }

    // ==================================================
    // 7. RETIRER UNE GARANTIE D'UNE ASSURANCE
    // ==================================================

    @PostMapping("/{assuranceId}/garanties/{garantieId}/retirer")
    public String retirerGarantie(
            @PathVariable Long assuranceId,
            @PathVariable Long garantieId,
            RedirectAttributes ra) {

        try {
            // On retire seulement le lien entre
            // l'assurance et la garantie.
            // La garantie reste dans MySQL.
            service.retirerGarantie(
                    assuranceId, garantieId);

            ra.addFlashAttribute("successMessage",
                    "La garantie a bien ete retiree de l'assurance.");

        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage",
                    e.getMessage());
        }

        return RETOUR;
    }

    // ==================================================
    // 8. METHODE UTILITAIRE : CONVERTIR UN MONTANT
    // ==================================================

    private Double convertirMontant(String valeur) {

        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(
                    "Le montant est obligatoire.");
        }

        try {
            // Accepte 120.50 ainsi que 120,50.
            return Double.valueOf(
                    valeur.trim().replace(',', '.'));

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Le montant saisi n'est pas valide.");
        }
    }
}
