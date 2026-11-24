package com.assurance.service;

import com.assurance.model.*;
import com.assurance.repository.PaiementRepository;
import com.assurance.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class PaiementService {

    private final PaiementRepository paiementRepository;
    private final UtilisateurRepository utilisateurRepository;

    public PaiementService(PaiementRepository paiementRepository,
                           UtilisateurRepository utilisateurRepository) {
        this.paiementRepository = paiementRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    /** Résumé affiché en haut de la page "Mes paiements". */
    public record ResumePaiements(double totalPaye,
                                  double totalEnAttente,
                                  long nbEnRetard,
                                  Paiement prochaineEcheance) {}

    public Client getClientByEmail(String email) {
        Utilisateur u = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable : " + email));
        if (!(u instanceof Client client)) {
            throw new IllegalStateException("L'utilisateur connecté n'est pas un client.");
        }
        return client;
    }

    /**
     * Paiements du client, éventuellement filtrés.
     * Filtres acceptés : null/"" (tous), "EFFECTUES", "EN_ATTENTE", "EN_RETARD", "ECHEANCES" (à venir).
     */
    @Transactional(readOnly = true)
    public List<Paiement> listerPaiementsClient(String emailClient, String filtre) {
        Client client = getClientByEmail(emailClient);
        List<Paiement> paiements = paiementRepository.findByClientIdWithDetails(client.getId());

        if (filtre == null || filtre.isBlank()) {
            return paiements;
        }
        LocalDate aujourdHui = LocalDate.now();
        return switch (filtre) {
            case "EFFECTUES" -> paiements.stream()
                    .filter(p -> p.getStatut() == StatutPaiement.VALIDE)
                    .toList();
            case "EN_ATTENTE" -> paiements.stream()
                    .filter(p -> p.getStatut() == StatutPaiement.EN_ATTENTE)
                    .toList();
            case "EN_RETARD" -> paiements.stream()
                    .filter(p -> estEnRetard(p, aujourdHui))
                    .toList();
            case "ECHEANCES" -> paiements.stream()
                    .filter(p -> p.getStatut() == StatutPaiement.EN_ATTENTE
                            && !p.getDateEcheance().isBefore(aujourdHui))
                    .sorted(Comparator.comparing(Paiement::getDateEcheance))
                    .toList();
            default -> throw new IllegalArgumentException("Filtre inconnu : " + filtre);
        };
    }

    @Transactional(readOnly = true)
    public ResumePaiements calculerResume(String emailClient) {
        Client client = getClientByEmail(emailClient);
        List<Paiement> paiements = paiementRepository.findByClientIdWithDetails(client.getId());
        LocalDate aujourdHui = LocalDate.now();

        double totalPaye = paiements.stream()
                .filter(p -> p.getStatut() == StatutPaiement.VALIDE)
                .mapToDouble(Paiement::getMontant).sum();
        double totalEnAttente = paiements.stream()
                .filter(p -> p.getStatut() == StatutPaiement.EN_ATTENTE)
                .mapToDouble(Paiement::getMontant).sum();
        long nbEnRetard = paiements.stream()
                .filter(p -> estEnRetard(p, aujourdHui))
                .count();
        Paiement prochaine = paiements.stream()
                .filter(p -> p.getStatut() == StatutPaiement.EN_ATTENTE
                        && !p.getDateEcheance().isBefore(aujourdHui))
                .min(Comparator.comparing(Paiement::getDateEcheance))
                .orElse(null);

        return new ResumePaiements(totalPaye, totalEnAttente, nbEnRetard, prochaine);
    }

    /** Une quittance n'est délivrée que pour un paiement validé appartenant au client connecté. */
    @Transactional(readOnly = true)
    public Paiement getQuittance(String emailClient, Long paiementId) {
        Paiement paiement = getPaiementDuClient(emailClient, paiementId);
        if (paiement.getStatut() != StatutPaiement.VALIDE) {
            throw new IllegalStateException("La quittance n'est disponible que pour un paiement validé.");
        }
        return paiement;
    }

    /** Le client règle une échéance en attente depuis son espace. */
    @Transactional
    public Paiement payerEcheance(String emailClient, Long paiementId, ModePaiement mode) {
        if (mode == null) {
            throw new IllegalArgumentException("Veuillez choisir un mode de paiement.");
        }
        Paiement paiement = getPaiementDuClient(emailClient, paiementId);
        if (paiement.getStatut() != StatutPaiement.EN_ATTENTE) {
            throw new IllegalStateException("Ce paiement n'est pas en attente de règlement.");
        }
        StatutContrat statutContrat = paiement.getContrat().getStatut();
        if (statutContrat == StatutContrat.RESILIE) {
            throw new IllegalStateException("Le contrat " + paiement.getContrat().getNumeroContrat()
                    + " est résilié : ce paiement ne peut plus être réglé.");
        }
        paiement.setModePaiement(mode);
        paiement.validerPaiement();
        return paiementRepository.save(paiement);
    }

    public boolean estEnRetard(Paiement p, LocalDate aujourdHui) {
        return p.getStatut() == StatutPaiement.EN_ATTENTE && p.getDateEcheance().isBefore(aujourdHui);
    }

    private Paiement getPaiementDuClient(String emailClient, Long paiementId) {
        Client client = getClientByEmail(emailClient);
        Paiement paiement = paiementRepository.findByIdWithDetails(paiementId)
                .orElseThrow(() -> new IllegalArgumentException("Paiement introuvable."));
        if (!Objects.equals(paiement.getContrat().getClient().getId(), client.getId())) {
            throw new SecurityException("Accès refusé à ce paiement.");
        }
        return paiement;
    }
}
