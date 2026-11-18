package com.assurance.controller;

import com.assurance.model.Utilisateur;
import com.assurance.repository.UtilisateurRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    private final UtilisateurRepository utilisateurRepository;

    public AuthController(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Authentication auth, Model model) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(auth.getName())
            .orElseThrow();
        model.addAttribute("utilisateur", utilisateur);
        return "dashboard";
    }
}