package com.assurance.service;

import com.assurance.model.*;
import com.assurance.repository.ContratRepository;
import com.assurance.repository.GarantieRepository;
import com.assurance.repository.TypeAssuranceRepository;
import com.assurance.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ClientContratService {

    private final ContratRepository contratRepository;
    private final TypeAssuranceRepository typeAssuranceRepository;
    private final GarantieRepository garantieRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final EcheancierService echeancierService;

    public ClientContratService(ContratRepository contratRepository,
                                TypeAssuranceRepository typeAssuranceRepository,
                                GarantieRepository garantieRepository,
                                UtilisateurRepository utilisateurRepository,
                                EcheancierService echeancierService) {
        this.contratRepository = contratRepository;
        this.typeAssuranceRepository = typeAssuranceRepository;
        this.garantieRepository = garantieRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.echeancierService = echeancierService;
    }

    public Client getClientByEmail(String email) {
        Utilisateur u = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable : " + email));
        if (!(u instanceof Client)) {
            throw new IllegalStateException("L'utilisateur connecté n'est pas un client.");
        }
        return (Client) u;
    }

    @Transactional(readOnly = true)
    public List<Contrat> listerContratsClient(String emailClient) {
        Client client = getClientByEmail(emailClient);
        return contratRepository.findByClientIdWithDetails(client.getId());
    }

    @Transactional(readOnly = true)
    public List<TypeAssurance> listerOffresDisponibles() {
        List<TypeAssurance> offres = typeAssuranceRepository.findAll();
        offres.forEach(o -> o.getGaranties().size());
        return offres;
    }

    @Transactional
    public Contrat souscrireContrat(String emailClient, Long typeAssuranceId, int dureeMois) {
        if (dureeMois != 12 && dureeMois != 24 && dureeMois != 36) {
            throw new IllegalArgumentException("Durée d'engagement invalide.");
        }

        Client client = getClientByEmail(emailClient);
        TypeAssurance offre = typeAssuranceRepository.findById(typeAssuranceId)
                .orElseThrow(() -> new IllegalArgumentException("Formule d'assurance introuvable."));

        LocalDate dateDebut = LocalDate.now();
        LocalDate dateFin = dateDebut.plusMonths(dureeMois);
        String numeroContrat = genererNumeroContrat();

        Contrat contrat = new Contrat(numeroContrat, dateDebut, dateFin, offre.getPrixDeBase(), client, offre);
        contrat.setStatut(StatutContrat.EN_ATTENTE);
        contrat.setGaranties(new ArrayList<>(offre.getGaranties()));

        return contratRepository.save(contrat);
    }

    @Transactional
    public void resilierContrat(String emailClient, Long contratId) {
        Client client = getClientByEmail(emailClient);
        Contrat contrat = contratRepository.findByIdWithDetails(contratId)
                .orElseThrow(() -> new IllegalArgumentException("Contrat introuvable."));

        if (!contrat.getClient().getId().equals(client.getId())) {
            throw new SecurityException("Accès refusé à ce contrat.");
        }

        if (contrat.getStatut() == StatutContrat.ACTIF || contrat.getStatut() == StatutContrat.EN_ATTENTE) {
            contrat.resilier();
            contratRepository.save(contrat);
            echeancierService.annulerEcheancesFutures(contrat);
        }
    }

    @Transactional
    public void renouvelerContratClient(String emailClient, Long contratId) {
        Client client = getClientByEmail(emailClient);
        Contrat contrat = contratRepository.findByIdWithDetails(contratId)
                .orElseThrow(() -> new IllegalArgumentException("Contrat introuvable."));

        if (!contrat.getClient().getId().equals(client.getId())) {
            throw new SecurityException("Accès refusé à ce contrat.");
        }

        if (contrat.getStatut() == StatutContrat.ACTIF || contrat.getStatut() == StatutContrat.EXPIRE) {
            LocalDate base = (contrat.getDateFin() != null && contrat.getDateFin().isAfter(LocalDate.now()))
                    ? contrat.getDateFin()
                    : LocalDate.now();
            contrat.renouveler(base.plusYears(1));
            contratRepository.save(contrat);
            echeancierService.synchroniser(contrat);
        }
    }

    // ===== Méthodes Agent / Admin =====

    @Transactional(readOnly = true)
    public List<Contrat> rechercherContrats(String motCle) {
        if (motCle == null || motCle.trim().isEmpty()) {
            return contratRepository.findAllWithDetails();
        }
        return contratRepository.rechercher(motCle.trim());
    }

    @Transactional(readOnly = true)
    public List<Garantie> listerToutesGaranties() {
        return garantieRepository.findAll();
    }

    @Transactional
    public void executerActionAgent(Long contratId, String action, Long garantieId) {
        Contrat contrat = contratRepository.findByIdWithDetails(contratId)
                .orElseThrow(() -> new IllegalArgumentException("Contrat introuvable."));

        switch (action) {
            case "activer" -> contrat.activer();
            case "suspendre" -> contrat.suspendre();
            case "resilier" -> contrat.resilier();
            case "renouveler" -> {
                LocalDate base = (contrat.getDateFin() != null && contrat.getDateFin().isAfter(LocalDate.now()))
                        ? contrat.getDateFin()
                        : LocalDate.now();
                contrat.renouveler(base.plusYears(1));
            }
            case "ajouterGarantie" -> {
                if (garantieId != null) {
                    Garantie g = garantieRepository.findById(garantieId)
                            .orElseThrow(() -> new IllegalArgumentException("Garantie introuvable."));
                    if (contrat.getGaranties().stream().noneMatch(x -> x.getId().equals(g.getId()))) {
                        contrat.getGaranties().add(g);
                    }
                }
            }
            case "retirerGarantie" -> {
                if (garantieId != null) {
                    contrat.getGaranties().removeIf(x -> x.getId().equals(garantieId));
                }
            }
            default -> throw new IllegalArgumentException("Action inconnue : " + action);
        }
        contratRepository.save(contrat);

        // Échéancier : créé / complété à l'activation et au renouvellement,
        // échéances futures annulées à la résiliation.
        switch (action) {
            case "activer", "renouveler" -> echeancierService.synchroniser(contrat);
            case "resilier" -> echeancierService.annulerEcheancesFutures(contrat);
            default -> { }
        }
    }

    private String genererNumeroContrat() {
        String code;
        do {
            code = "CT-" + LocalDate.now().getYear() + "-"
                    + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        } while (contratRepository.existsByNumeroContrat(code));
        return code;
    }
}