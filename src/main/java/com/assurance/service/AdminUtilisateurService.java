package com.assurance.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.assurance.model.Administrateur;
import com.assurance.model.Agent;
import com.assurance.model.Client;
import com.assurance.model.Role;
import com.assurance.model.Utilisateur;
import com.assurance.repository.UtilisateurRepository;

/**
 * Gestion des comptes par l'administrateur : création, modification, suppression et changement de rôle.
 * Les mots de passe sont toujours chiffrés avec le PasswordEncoder avant d'être sauvegardés.
 */
@Service
public class AdminUtilisateurService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern TELEPHONE = Pattern.compile("^0[0-9]{9}$");
    private static final Pattern SECU = Pattern.compile("^[0-9]{13,15}$");

    // Données saisies dans le formulaire (création et modification)
    public record UtilisateurForm(String nom, String prenom, String email, String motDePasse, Role role,
                                  String telephone, String adresse, String numeroSecuriteSociale,
                                  String matricule) {

        public static UtilisateurForm vide() {
            return new UtilisateurForm("", "", "", "", Role.CLIENT, "", "", "", "");
        }

        // Copie sans mot de passe, pour ne pas le réafficher après une erreur
        public UtilisateurForm sansMotDePasse() {
            return new UtilisateurForm(nom, prenom, email, "", role, telephone, adresse,
                    numeroSecuriteSociale, matricule);
        }
    }

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUtilisateurService(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Utilisateur> listerTous() {
        return utilisateurRepository.findAll(Sort.by("nom", "prenom"));
    }

    public Optional<Utilisateur> trouver(Long id) {
        return utilisateurRepository.findById(id);
    }

    // Pré-remplit le formulaire de modification à partir d'un compte existant
    public UtilisateurForm versForm(Utilisateur u) {
        String tel = "";
        String adr = "";
        String secu = "";
        String mat = "";
        if (u instanceof Client c) {
            tel = nz(c.getTelephone());
            adr = nz(c.getAdresse());
            secu = nz(c.getNumeroSecuriteSociale());
        } else if (u instanceof Agent a) {
            mat = nz(a.getMatricule());
        }
        return new UtilisateurForm(u.getNom(), u.getPrenom(), u.getEmail(), "", u.getRole(),
                tel, adr, secu, mat);
    }

    // Texte de la colonne « Détails » du tableau
    public String details(Utilisateur u) {
        if (u instanceof Client c) {
            return nz(c.getTelephone()) + " - " + nz(c.getAdresse());
        }
        if (u instanceof Agent a) {
            return "Matricule : " + nz(a.getMatricule());
        }
        return "-";
    }

    @Transactional
    public void creer(UtilisateurForm f) {
        validerCommun(f, true);
        verifierEmailLibre(f.email().trim(), null);
        utilisateurRepository.save(construire(f, passwordEncoder.encode(f.motDePasse())));
    }

    @Transactional
    public void modifier(Long id, UtilisateurForm f, String emailConnecte) {
        Utilisateur actuel = utilisateurRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
        validerCommun(f, false);
        verifierEmailLibre(f.email().trim(), id);

        if (emailConnecte.equalsIgnoreCase(actuel.getEmail()) && f.role() != Role.ADMIN) {
            throw new IllegalArgumentException("Vous ne pouvez pas retirer votre propre rôle administrateur.");
        }

        // Mot de passe vide = on garde l'ancien (déjà chiffré)
        String hash = vide(f.motDePasse()) ? actuel.getMotDePasse() : passwordEncoder.encode(f.motDePasse());

        if (actuel.getRole() == f.role()) {
            actuel.setNom(f.nom().trim());
            actuel.setPrenom(f.prenom().trim());
            actuel.setEmail(f.email().trim());
            actuel.setMotDePasse(hash);
            if (actuel instanceof Client c) {
                c.setTelephone(f.telephone().trim());
                c.setAdresse(f.adresse().trim());
                c.setNumeroSecuriteSociale(f.numeroSecuriteSociale().trim());
            } else if (actuel instanceof Agent a) {
                a.setMatricule(f.matricule().trim());
            }
            utilisateurRepository.save(actuel);
        } else {
            // Changement de rôle : avec l'héritage JOINED, on supprime l'ancien compte puis on recrée le bon type
            if (actuel instanceof Client c && !c.getContrats().isEmpty()) {
                throw new IllegalArgumentException("Ce client a des contrats : changer son rôle est impossible.");
            }
            LocalDate dateCreation = actuel.getDateCreation();
            utilisateurRepository.delete(actuel);
            utilisateurRepository.flush();
            Utilisateur nouveau = construire(f, hash);
            nouveau.setDateCreation(dateCreation);
            utilisateurRepository.save(nouveau);
        }
    }

    @Transactional
    public void supprimer(Long id, String emailConnecte) {
        Utilisateur u = utilisateurRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
        if (u.getEmail().equalsIgnoreCase(emailConnecte)) {
            throw new IllegalArgumentException("Vous ne pouvez pas supprimer votre propre compte.");
        }
        if (u instanceof Client c && !c.getContrats().isEmpty()) {
            throw new IllegalArgumentException("Ce client a encore des contrats : résiliez-les avant de supprimer le compte.");
        }
        utilisateurRepository.delete(u);
    }

    private void validerCommun(UtilisateurForm f, boolean creation) {
        if (vide(f.nom()) || vide(f.prenom()) || vide(f.email())) {
            throw new IllegalArgumentException("Le nom, le prénom et l'email sont obligatoires.");
        }
        if (!EMAIL.matcher(f.email().trim()).matches()) {
            throw new IllegalArgumentException("L'adresse email n'est pas valide.");
        }
        if (f.role() == null) {
            throw new IllegalArgumentException("Le rôle est obligatoire.");
        }
        if (creation && vide(f.motDePasse())) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire pour un nouveau compte.");
        }
        if (f.role() == Role.CLIENT) {
            if (vide(f.telephone()) || !TELEPHONE.matcher(f.telephone().trim()).matches()) {
                throw new IllegalArgumentException("Le téléphone doit contenir 10 chiffres et commencer par 0.");
            }
            if (vide(f.adresse())) {
                throw new IllegalArgumentException("L'adresse est obligatoire pour un client.");
            }
            if (vide(f.numeroSecuriteSociale()) || !SECU.matcher(f.numeroSecuriteSociale().trim()).matches()) {
                throw new IllegalArgumentException("Le numéro de sécurité sociale doit contenir entre 13 et 15 chiffres.");
            }
        }
        if (f.role() == Role.AGENT && vide(f.matricule())) {
            throw new IllegalArgumentException("Le matricule est obligatoire pour un agent.");
        }
    }

    private void verifierEmailLibre(String email, Long idExclu) {
        Optional<Utilisateur> existant = utilisateurRepository.findByEmail(email);
        if (existant.isPresent() && !existant.get().getId().equals(idExclu)) {
            throw new IllegalArgumentException("Cette adresse email est déjà utilisée par un autre compte.");
        }
    }

    // Crée le bon type d'utilisateur selon le rôle choisi
    private Utilisateur construire(UtilisateurForm f, String hash) {
        String nom = f.nom().trim();
        String prenom = f.prenom().trim();
        String email = f.email().trim();
        return switch (f.role()) {
            case CLIENT -> new Client(nom, prenom, email, hash,
                    f.telephone().trim(), f.adresse().trim(), f.numeroSecuriteSociale().trim());
            case AGENT -> new Agent(nom, prenom, email, hash, f.matricule().trim());
            case ADMIN -> new Administrateur(nom, prenom, email, hash);
        };
    }

    private static boolean vide(String s) {
        return s == null || s.isBlank();
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
