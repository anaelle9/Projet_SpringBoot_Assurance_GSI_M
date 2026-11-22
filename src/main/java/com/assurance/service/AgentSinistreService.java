
package com.assurance.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.assurance.model.Agent;
import com.assurance.model.Role;
import com.assurance.model.Sinistre;
import com.assurance.model.StatutSinistre;
import com.assurance.model.Utilisateur;
import com.assurance.repository.UtilisateurRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Service
public class AgentSinistreService {

    private final UtilisateurRepository utilisateurRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public AgentSinistreService(
            UtilisateurRepository utilisateurRepository) {

        this.utilisateurRepository = utilisateurRepository;
    }

    // Recuperer tous les sinistres et les informations
    // necessaires pour le tableau de l'agent.
    @Transactional(readOnly = true)
    public List<Sinistre> listerTousLesSinistres() {

        return entityManager.createQuery(
            "SELECT s FROM Sinistre s "
            + "JOIN FETCH s.contrat c "
            + "JOIN FETCH c.client "
            + "ORDER BY s.dateDeclaration DESC, s.id DESC",
            Sinistre.class
        ).getResultList();
    }

    // Traiter un sinistre existant.
    @Transactional
    public void traiterSinistre(String email,
                                Long sinistreId,
                                String action,
                                String commentaire) {

        // Identifier l'utilisateur connecte.
        Utilisateur utilisateur = utilisateurRepository
            .findByEmail(email)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Utilisateur introuvable."
                )
            );

        // Seuls les agents et administrateurs sont autorises.
        if (utilisateur.getRole() != Role.AGENT
                && utilisateur.getRole() != Role.ADMIN) {

            throw new IllegalArgumentException(
                "Vous n'avez pas le droit de traiter un sinistre."
            );
        }

        if (sinistreId == null) {
            throw new IllegalArgumentException(
                "Identifiant du sinistre manquant."
            );
        }

        // Recuperer le sinistre depuis MySQL.
        Sinistre sinistre = entityManager.find(
            Sinistre.class, sinistreId
        );

        if (sinistre == null) {
            throw new IllegalArgumentException(
                "Sinistre introuvable."
            );
        }

        // Eviter de modifier un dossier deja termine.
        if (sinistre.getStatut() == StatutSinistre.ACCEPTE
                || sinistre.getStatut() == StatutSinistre.REFUSE
                || sinistre.getStatut() == StatutSinistre.INDEMNISE) {

            throw new IllegalArgumentException(
                "Ce sinistre a deja ete traite."
            );
        }

        if (commentaire != null
                && commentaire.length() > 2000) {

            throw new IllegalArgumentException(
                "Le commentaire est trop long."
            );
        }

        String texte = commentaire == null
            ? ""
            : commentaire.trim();

        // PREMIERE ETAPE : mettre le dossier en analyse.
        if ("analyser".equals(action)) {

            if (sinistre.getStatut() != StatutSinistre.DECLARE) {
                throw new IllegalArgumentException(
                    "Seul un sinistre declare peut passer en analyse."
                );
            }

            sinistre.setStatut(StatutSinistre.EN_ANALYSE);
        }

        // DEUXIEME ETAPE : accepter le sinistre.
        else if ("accepter".equals(action)) {

            if (sinistre.getStatut() != StatutSinistre.EN_ANALYSE) {
                throw new IllegalArgumentException(
                    "Le sinistre doit etre en analyse avant acceptation."
                );
            }

            sinistre.setStatut(StatutSinistre.ACCEPTE);
        }

        // OU refuser le sinistre.
        else if ("refuser".equals(action)) {

            if (sinistre.getStatut() != StatutSinistre.EN_ANALYSE) {
                throw new IllegalArgumentException(
                    "Le sinistre doit etre en analyse avant refus."
                );
            }

            if (texte.isBlank()) {
                throw new IllegalArgumentException(
                    "Un motif est obligatoire pour refuser un sinistre."
                );
            }

            sinistre.setStatut(StatutSinistre.REFUSE);
        }

        else {
            throw new IllegalArgumentException(
                "Action inconnue."
            );
        }

        // Enregistrer le commentaire si l'agent en a saisi un.
        if (!texte.isBlank()) {
            sinistre.setCommentaireAgent(texte);
        }

        // Affecter l'agent responsable du traitement.
        if (utilisateur instanceof Agent) {
            sinistre.setAgentInstructeur((Agent) utilisateur);
        }

        // Hibernate enregistre automatiquement les changements
        // a la fin de la transaction.
    }
}
