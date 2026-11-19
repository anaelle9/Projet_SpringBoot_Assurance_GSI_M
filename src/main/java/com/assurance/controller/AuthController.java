package com.assurance.controller;

import com.assurance.model.Client;
import com.assurance.model.Utilisateur;
import com.assurance.repository.UtilisateurRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Authentication auth) {
        if (auth != null && auth.isAuthenticated()) {
            return "redirect:/dashboard";
        }
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(
            @RequestParam String nom,
            @RequestParam String prenom,
            @RequestParam String email,
            @RequestParam String telephone,
            @RequestParam String adresse,
            @RequestParam String numeroSecuriteSociale,
            @RequestParam String motDePasse,
            Model model,
            HttpServletRequest request) {

        if (estVide(nom) || estVide(prenom) || estVide(email) || estVide(telephone)
                || estVide(adresse) || estVide(numeroSecuriteSociale) || estVide(motDePasse)) {
            model.addAttribute("errorMessage", "Veuillez remplir tous les champs.");
            garderSaisie(model, nom, prenom, email, telephone, adresse, numeroSecuriteSociale);
            return "register";
        }

        String telClean = telephone.trim();
        if (!telClean.matches("^0[0-9]{9}$")) {
            model.addAttribute("errorMessage", "Le numéro de téléphone doit contenir exactement 10 chiffres et commencer par 0.");
            garderSaisie(model, nom, prenom, email, telephone, adresse, numeroSecuriteSociale);
            return "register";
        }

        String secuClean = numeroSecuriteSociale.trim();
        if (!secuClean.matches("^[0-9]{13,15}$")) {
            model.addAttribute("errorMessage", "Le numéro de sécurité sociale doit contenir uniquement 13 à 15 chiffres.");
            garderSaisie(model, nom, prenom, email, telephone, adresse, numeroSecuriteSociale);
            return "register";
        }

        String emailClean = email.trim();
        if (utilisateurRepository.findByEmail(emailClean).isPresent()) {
            model.addAttribute("errorMessage", "Cette adresse email est déjà utilisée.");
            garderSaisie(model, nom, prenom, email, telephone, adresse, numeroSecuriteSociale);
            return "register";
        }

        Client nouveauClient = new Client(
                nom.trim(),
                prenom.trim(),
                emailClean,
                passwordEncoder.encode(motDePasse),
                telClean,
                adresse.trim(),
                secuClean
        );
        utilisateurRepository.save(nouveauClient);

        // Connexion automatique après inscription
        authentifierUtilisateur(nouveauClient, request);

        return "redirect:/dashboard";
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Authentication auth, Model model) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(auth.getName())
                .orElseThrow();
        model.addAttribute("utilisateur", utilisateur);
        model.addAttribute("isClient", utilisateur instanceof Client);
        return "dashboard";
    }

    @PostMapping("/dashboard")
    public String updateProfile(
            Authentication auth,
            @RequestParam String nom,
            @RequestParam String prenom,
            @RequestParam String email,
            @RequestParam(required = false) String telephone,
            @RequestParam(required = false) String adresse,
            @RequestParam(required = false) String numeroSecuriteSociale,
            @RequestParam(required = false) String motDePasse,
            Model model,
            HttpServletRequest request) {

        Utilisateur u = utilisateurRepository.findByEmail(auth.getName())
                .orElseThrow();
        model.addAttribute("utilisateur", u);
        model.addAttribute("isClient", u instanceof Client);

        if (estVide(nom) || estVide(prenom) || estVide(email)) {
            model.addAttribute("errorMessage", "Le nom, le prénom et l'email sont obligatoires.");
            return "dashboard";
        }

        String nouvelEmail = email.trim();
        if (!nouvelEmail.equalsIgnoreCase(u.getEmail())
                && utilisateurRepository.findByEmail(nouvelEmail).isPresent()) {
            model.addAttribute("errorMessage", "Cette adresse email est déjà utilisée par un autre compte.");
            return "dashboard";
        }

        if (u instanceof Client c) {
            if (estVide(telephone) || estVide(adresse) || estVide(numeroSecuriteSociale)) {
                model.addAttribute("errorMessage", "Le téléphone, l'adresse et le numéro de sécurité sociale sont obligatoires.");
                return "dashboard";
            }

            String telClean = telephone.trim();
            if (!telClean.matches("^0[0-9]{9}$")) {
                model.addAttribute("errorMessage", "Le numéro de téléphone doit contenir exactement 10 chiffres et commencer par 0.");
                return "dashboard";
            }

            String secuClean = numeroSecuriteSociale.trim();
            if (!secuClean.matches("^[0-9]{13,15}$")) {
                model.addAttribute("errorMessage", "Le numéro de sécurité sociale doit contenir uniquement 13 à 15 chiffres.");
                return "dashboard";
            }

            c.setTelephone(telClean);
            c.setAdresse(adresse.trim());
            c.setNumeroSecuriteSociale(secuClean);
        }

        boolean emailModifie = !nouvelEmail.equals(u.getEmail());
        u.setNom(nom.trim());
        u.setPrenom(prenom.trim());
        u.setEmail(nouvelEmail);

        if (motDePasse != null && !motDePasse.trim().isEmpty()) {
            u.setMotDePasse(passwordEncoder.encode(motDePasse));
        }

        u = utilisateurRepository.save(u);

        if (emailModifie) {
            authentifierUtilisateur(u, request);
        }

        model.addAttribute("utilisateur", u);
        model.addAttribute("isClient", u instanceof Client);
        model.addAttribute("successMessage", "Vos informations personnelles ont bien été mises à jour.");
        return "dashboard";
    }

    private void authentifierUtilisateur(Utilisateur u, HttpServletRequest request) {
        UserDetails userDetails = User.withUsername(u.getEmail())
                .password(u.getMotDePasse())
                .roles(u.getRole().name())
                .build();
        Authentication newAuth = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(newAuth);
        SecurityContextHolder.setContext(context);
        HttpSession session = request.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
    }

    private boolean estVide(String val) {
        return val == null || val.trim().isEmpty();
    }

    private void garderSaisie(Model model, String nom, String prenom, String email,
                              String telephone, String adresse, String numeroSecu) {
        model.addAttribute("nom", nom);
        model.addAttribute("prenom", prenom);
        model.addAttribute("email", email);
        model.addAttribute("telephone", telephone);
        model.addAttribute("adresse", adresse);
        model.addAttribute("numeroSecuriteSociale", numeroSecu);
    }
}