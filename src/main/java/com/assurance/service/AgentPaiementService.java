package com.assurance.service;

import com.assurance.model.*;
import com.assurance.repository.ContratRepository;
import com.assurance.repository.PaiementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Espace agent : consultation et enregistrement des paiements de tous les clients. */
@Service
public class AgentPaiementService {

    private static final double MONTANT_MAX = 1_000_000.0;

    private final PaiementRepository paiementRepository;
    private final ContratRepository contratRepository;
    private final EcheancierService echeancierService;

    public AgentPaiementService(PaiementRepository paiementRepository,
                                ContratRepository contratRepository,
                                EcheancierService echeancierService) {
        this.paiementRepository = paiementRepository;
        this.contratRepository = contratRepository;
        this.echeancierService = echeancierService;
    }

    public record ResumeAgent(double encaisse, double enAttente, double enRetard, long nbEnRetard, long nbEchoues) {}

    /**
     * Filtres : "" (tous), "EN_ATTENTE", "EN_RETARD", "VALIDE", "ECHOUE", "A_VENIR".
     */
    @Transactional(readOnly = true)
    public List<Paiement> lister(String q, String filtre) {
        List<Paiement> paiements = (q == null || q.isBlank())
                ? paiementRepository.findAllWithDetails()
                : paiementRepository.rechercher(q.trim());
        if (filtre == null || filtre.isBlank()) {
            return paiements;
        }
        LocalDate aujourdHui = LocalDate.now();
        return switch (filtre) {
            case "EN_ATTENTE" -> paiements.stream().filter(p -> p.getStatut() == StatutPaiement.EN_ATTENTE).toList();
            case "EN_RETARD" -> paiements.stream().filter(p -> estEnRetard(p, aujourdHui)).toList();
            case "A_VENIR" -> paiements.stream()
                    .filter(p -> p.getStatut() == StatutPaiement.EN_ATTENTE && !p.getDateEcheance().isBefore(aujourdHui))
                    .toList();
            case "VALIDE" -> paiements.stream().filter(p -> p.getStatut() == StatutPaiement.VALIDE).toList();
            case "ECHOUE" -> paiements.stream().filter(p -> p.getStatut() == StatutPaiement.ECHOUE).toList();
            default -> throw new IllegalArgumentException("Filtre inconnu : " + filtre);
        };
    }

    @Transactional(readOnly = true)
    public ResumeAgent resume() {
        List<Paiement> tous = paiementRepository.findAll();
        LocalDate aujourdHui = LocalDate.now();
        double encaisse = tous.stream().filter(p -> p.getStatut() == StatutPaiement.VALIDE)
                .mapToDouble(Paiement::getMontant).sum();
        double enAttente = tous.stream().filter(p -> p.getStatut() == StatutPaiement.EN_ATTENTE)
                .mapToDouble(Paiement::getMontant).sum();
        List<Paiement> retards = tous.stream().filter(p -> estEnRetard(p, aujourdHui)).toList();
        long nbEchoues = tous.stream().filter(p -> p.getStatut() == StatutPaiement.ECHOUE).count();
        return new ResumeAgent(encaisse, enAttente,
                retards.stream().mapToDouble(Paiement::getMontant).sum(), retards.size(), nbEchoues);
    }

    /** Contrats pour lesquels un agent peut saisir un paiement. */
    @Transactional(readOnly = true)
    public List<Contrat> contratsPayables() {
        return contratRepository.findAllWithDetails().stream()
                .filter(c -> c.getStatut() != StatutContrat.EN_ATTENTE)
                .toList();
    }

    /** L'agent enregistre la réception d'un paiement attendu (ou précédemment échoué). */
    @Transactional
    public Paiement encaisser(Long paiementId, ModePaiement mode) {
        if (mode == null) {
            throw new IllegalArgumentException("Veuillez choisir un mode de paiement.");
        }
        Paiement p = trouver(paiementId);
        if (p.getStatut() != StatutPaiement.EN_ATTENTE && p.getStatut() != StatutPaiement.ECHOUE) {
            throw new IllegalStateException("Le paiement " + p.getIdentifiantTransaction() + " est déjà réglé.");
        }
        p.setModePaiement(mode);
        p.validerPaiement();
        return paiementRepository.save(p);
    }

    /** L'agent signale un rejet (prélèvement refusé, chèque sans provision…). */
    @Transactional
    public Paiement marquerEchoue(Long paiementId) {
        Paiement p = trouver(paiementId);
        if (p.getStatut() != StatutPaiement.EN_ATTENTE) {
            throw new IllegalStateException("Seul un paiement en attente peut être marqué comme échoué.");
        }
        p.setStatut(StatutPaiement.ECHOUE);
        return paiementRepository.save(p);
    }

    /** Saisie manuelle d'un paiement (régularisation, paiement exceptionnel…). */
    @Transactional
    public Paiement enregistrerPaiementManuel(Long contratId, Double montant, LocalDate dateEcheance,
                                              ModePaiement mode, boolean dejaEncaisse) {
        if (contratId == null) {
            throw new IllegalArgumentException("Veuillez choisir un contrat.");
        }
        if (montant == null || !Double.isFinite(montant) || montant <= 0) {
            throw new IllegalArgumentException("Le montant doit être supérieur à zéro.");
        }
        if (montant > MONTANT_MAX) {
            throw new IllegalArgumentException("Le montant ne peut pas dépasser 1 000 000 €.");
        }
        if (dateEcheance == null) {
            throw new IllegalArgumentException("La date d'échéance est obligatoire.");
        }
        if (mode == null) {
            throw new IllegalArgumentException("Veuillez choisir un mode de paiement.");
        }
        Contrat contrat = contratRepository.findById(contratId)
                .orElseThrow(() -> new IllegalArgumentException("Contrat introuvable."));
        if (contrat.getStatut() == StatutContrat.EN_ATTENTE) {
            throw new IllegalStateException("Le contrat " + contrat.getNumeroContrat()
                    + " n'est pas encore activé : aucun paiement ne peut y être rattaché.");
        }

        String identifiant;
        do {
            identifiant = EcheancierService.PREFIXE_MANUEL + contrat.getNumeroContrat() + "-"
                    + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        } while (paiementRepository.existsByIdentifiantTransaction(identifiant));

        Paiement p = new Paiement(identifiant, Math.round(montant * 100.0) / 100.0, dateEcheance, mode, contrat);
        if (dejaEncaisse) {
            p.validerPaiement();
        }
        return paiementRepository.save(p);
    }

    /** Génère (ou complète) l'échéancier mensuel d'un contrat actif. */
    @Transactional
    public int genererEcheancier(Long contratId) {
        Contrat contrat = contratRepository.findById(contratId)
                .orElseThrow(() -> new IllegalArgumentException("Contrat introuvable."));
        if (contrat.getStatut() != StatutContrat.ACTIF && contrat.getStatut() != StatutContrat.SUSPENDU) {
            throw new IllegalStateException("L'échéancier ne peut être généré que pour un contrat actif ou suspendu.");
        }
        return echeancierService.synchroniser(contrat);
    }

    public boolean estEnRetard(Paiement p, LocalDate aujourdHui) {
        return p.getStatut() == StatutPaiement.EN_ATTENTE && p.getDateEcheance().isBefore(aujourdHui);
    }

    private Paiement trouver(Long id) {
        return paiementRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new IllegalArgumentException("Paiement introuvable."));
    }
}
