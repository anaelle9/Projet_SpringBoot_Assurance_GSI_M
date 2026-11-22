
package com.assurance.service;

import com.assurance.model.Client;
import com.assurance.model.Contrat;
import com.assurance.model.Sinistre;
import com.assurance.model.StatutContrat;
import com.assurance.model.TypeSinistre;
import com.assurance.model.Utilisateur;

import com.assurance.repository.ContratRepository;
import com.assurance.repository.SinistreRepository;
import com.assurance.repository.UtilisateurRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class SinistreService {

    private final SinistreRepository sinistreRepository;
    private final ContratRepository contratRepository;
    private final UtilisateurRepository utilisateurRepository;

    // Spring Boot injecte automatiquement les repositories.
    public SinistreService(SinistreRepository sinistreRepository,
                           ContratRepository contratRepository,
                           UtilisateurRepository utilisateurRepository) {

        this.sinistreRepository = sinistreRepository;
        this.contratRepository = contratRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    // Retrouver le client actuellement connecte.
    private Client trouverClient(String email) {

        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() ->
                    new IllegalArgumentException("Utilisateur introuvable."));

        if (!(utilisateur instanceof Client)) {
            throw new IllegalArgumentException(
                "Le compte connecte n'est pas un compte client.");
        }

        return (Client) utilisateur;
    }

    // Recuperer les contrats du client pour le formulaire.
    @Transactional(readOnly = true)
    public List<Contrat> listerContratsClient(String email) {

        Client client = trouverClient(email);

        return contratRepository.findByClientIdWithDetails(client.getId());
    }

    // Afficher uniquement les sinistres du client connecte.
    @Transactional(readOnly = true)
    public List<Sinistre> listerSinistresClient(String email) {

        Client client = trouverClient(email);

        return sinistreRepository.findByClientIdAvecDetails(client.getId());
    }

    // Creer une declaration de sinistre.
    @Transactional
    public Sinistre declarerSinistre(String email,
                                    Long contratId,
                                    LocalDate dateSurvenance,
                                    TypeSinistre typeSinistre,
                                    String description,
                                    Double montantEstime) {

        Client client = trouverClient(email);

        // Verification des champs obligatoires.
        if (contratId == null || dateSurvenance == null
                || typeSinistre == null) {

            throw new IllegalArgumentException(
                "Veuillez remplir tous les champs obligatoires.");
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                "La description du sinistre est obligatoire.");
        }

        if (description.length() > 5000) {
            throw new IllegalArgumentException(
                "La description est trop longue.");
        }

        // La date du sinistre ne peut pas etre future.
        if (dateSurvenance.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                "La date du sinistre ne peut pas etre dans le futur.");
        }

        // Le montant doit etre positif ou nul.
        if (montantEstime != null &&
                (!Double.isFinite(montantEstime) || montantEstime < 0)) {

            throw new IllegalArgumentException(
                "Le montant estime est invalide.");
        }

        // Rechercher le contrat dans la base de donnees.
        Contrat contrat = contratRepository.findById(contratId)
                .orElseThrow(() ->
                    new IllegalArgumentException("Contrat introuvable."));

        // Securite : verifier que le contrat appartient au client.
        if (!contrat.getClient().getId().equals(client.getId())) {
            throw new IllegalArgumentException(
                "Ce contrat ne vous appartient pas.");
        }

        // Un contrat doit etre actif.
        if (contrat.getStatut() != StatutContrat.ACTIF) {
            throw new IllegalArgumentException(
                "Le contrat doit etre actif pour declarer un sinistre.");
        }

        // Verifier que le sinistre a eu lieu pendant le contrat.
        if (dateSurvenance.isBefore(contrat.getDateDebut())
                || dateSurvenance.isAfter(contrat.getDateFin())) {

            throw new IllegalArgumentException(
                "La date du sinistre est hors de la periode du contrat.");
        }

        // Generer un numero de sinistre unique.
        String numero;

        do {
            numero = "SIN-" + UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();

        } while (sinistreRepository.existsByNumeroSinistre(numero));

        // Creer l'objet Sinistre avec le constructeur existant.
        Sinistre sinistre = new Sinistre(
                numero,
                dateSurvenance,
                typeSinistre,
                description.trim(),
                montantEstime,
                contrat
        );

        // Enregistrer dans MySQL et retourner le sinistre.
        return sinistreRepository.save(sinistre);
    }
}
