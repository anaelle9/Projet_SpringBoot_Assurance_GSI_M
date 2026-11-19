package com.assurance.service;

import com.assurance.model.*;
import com.assurance.repository.ContratRepository;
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
    private final UtilisateurRepository utilisateurRepository;

    public ClientContratService(ContratRepository contratRepository,
                                TypeAssuranceRepository typeAssuranceRepository,
                                UtilisateurRepository utilisateurRepository) {
        this.contratRepository = contratRepository;
        this.typeAssuranceRepository = typeAssuranceRepository;
        this.utilisateurRepository = utilisateurRepository;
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
        return contratRepository.findByClientIdOrderByIdDesc(client.getId());
    }

    @Transactional(readOnly = true)
    public List<TypeAssurance> listerOffresDisponibles() {
        List<TypeAssurance> offres = typeAssuranceRepository.findAll();
        // Initialise les garanties (LAZY) avant le rendu Thymeleaf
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
        Contrat contrat = contratRepository.findById(contratId)
                .orElseThrow(() -> new IllegalArgumentException("Contrat introuvable."));

        if (!contrat.getClient().getId().equals(client.getId())) {
            throw new SecurityException("Accès refusé à ce contrat.");
        }

        if (contrat.getStatut() == StatutContrat.ACTIF || contrat.getStatut() == StatutContrat.EN_ATTENTE) {
            contrat.resilier();
            contratRepository.save(contrat);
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