package com.assurance.service;

import com.assurance.model.*;
import com.assurance.repository.ClientRepository;
import com.assurance.repository.ContratRepository;
import com.assurance.repository.GarantieRepository;
import com.assurance.repository.TypeAssuranceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Espace agent : création et modification complète d'un contrat. */
@Service
public class AgentContratService {

    private static final double PRIME_MAX = 1_000_000.0;

    private final ContratRepository contratRepository;
    private final ClientRepository clientRepository;
    private final TypeAssuranceRepository typeAssuranceRepository;
    private final GarantieRepository garantieRepository;
    private final EcheancierService echeancierService;

    public AgentContratService(ContratRepository contratRepository,
                               ClientRepository clientRepository,
                               TypeAssuranceRepository typeAssuranceRepository,
                               GarantieRepository garantieRepository,
                               EcheancierService echeancierService) {
        this.contratRepository = contratRepository;
        this.clientRepository = clientRepository;
        this.typeAssuranceRepository = typeAssuranceRepository;
        this.garantieRepository = garantieRepository;
        this.echeancierService = echeancierService;
    }

    /** Données saisies dans le formulaire agent. */
    public record ContratForm(Long clientId, Long typeAssuranceId, LocalDate dateDebut, LocalDate dateFin,
                              Double prime, List<Long> garantieIds, boolean activer) {

        public static ContratForm nouveau(Long clientId) {
            LocalDate debut = LocalDate.now();
            return new ContratForm(clientId, null, debut, debut.plusYears(1), null, new ArrayList<>(), true);
        }

        public static ContratForm depuis(Contrat c) {
            return new ContratForm(c.getClient().getId(), c.getTypeAssurance().getId(), c.getDateDebut(),
                    c.getDateFin(), c.getPrime(),
                    c.getGaranties().stream().map(Garantie::getId).toList(),
                    c.getStatut() == StatutContrat.ACTIF);
        }

        public boolean contientGarantie(Long id) {
            return garantieIds != null && garantieIds.contains(id);
        }
    }

    @Transactional(readOnly = true)
    public List<Client> listerClients() {
        return clientRepository.findAllByOrderByNomAscPrenomAsc();
    }

    @Transactional(readOnly = true)
    public List<TypeAssurance> listerTypes() {
        List<TypeAssurance> types = typeAssuranceRepository.findAll();
        types.forEach(t -> t.getGaranties().size()); // chargement pour la vue
        return types;
    }

    @Transactional(readOnly = true)
    public List<Garantie> listerGaranties() {
        return garantieRepository.findAllByOrderByNomAsc();
    }

    @Transactional(readOnly = true)
    public Contrat trouver(Long id) {
        return contratRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new IllegalArgumentException("Contrat introuvable."));
    }

    @Transactional
    public Contrat creer(ContratForm f) {
        Client client = verifierClient(f.clientId());
        TypeAssurance type = verifierType(f.typeAssuranceId());
        verifierDatesEtPrime(f);
        List<Garantie> garanties = chargerGaranties(f.garantieIds(), type);

        Contrat contrat = new Contrat(genererNumero(), f.dateDebut(), f.dateFin(), arrondir(f.prime()), client, type);
        contrat.setGaranties(garanties);
        contrat.setStatut(f.activer() ? StatutContrat.ACTIF : StatutContrat.EN_ATTENTE);
        contrat = contratRepository.save(contrat);

        echeancierService.synchroniser(contrat);
        return contrat;
    }

    @Transactional
    public Contrat modifier(Long contratId, ContratForm f) {
        Contrat contrat = trouver(contratId);
        if (contrat.getStatut() == StatutContrat.RESILIE) {
            throw new IllegalStateException("Un contrat résilié ne peut plus être modifié.");
        }
        TypeAssurance type = verifierType(f.typeAssuranceId());
        verifierDatesEtPrime(f);
        List<Garantie> garanties = chargerGaranties(f.garantieIds(), type);

        // Le titulaire d'un contrat ne change pas.
        contrat.setTypeAssurance(type);
        contrat.setDateDebut(f.dateDebut());
        contrat.setDateFin(f.dateFin());
        contrat.setPrime(arrondir(f.prime()));
        contrat.getGaranties().clear();
        contrat.getGaranties().addAll(garanties);
        contrat = contratRepository.save(contrat);

        // Prime ou dates modifiées : on remet l'échéancier en cohérence.
        echeancierService.synchroniser(contrat);
        return contrat;
    }

    // ===== Validation côté serveur =====

    private Client verifierClient(Long clientId) {
        if (clientId == null) {
            throw new IllegalArgumentException("Veuillez choisir un client.");
        }
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client introuvable."));
        if (!client.isActif()) {
            throw new IllegalStateException("Le compte de ce client est désactivé : impossible de lui créer un contrat.");
        }
        return client;
    }

    private TypeAssurance verifierType(Long typeId) {
        if (typeId == null) {
            throw new IllegalArgumentException("Veuillez choisir une formule d'assurance.");
        }
        return typeAssuranceRepository.findById(typeId)
                .orElseThrow(() -> new IllegalArgumentException("Formule d'assurance introuvable."));
    }

    private void verifierDatesEtPrime(ContratForm f) {
        if (f.dateDebut() == null || f.dateFin() == null) {
            throw new IllegalArgumentException("Les dates de début et de fin sont obligatoires.");
        }
        if (!f.dateFin().isAfter(f.dateDebut())) {
            throw new IllegalArgumentException("La date de fin doit être postérieure à la date de début.");
        }
        if (f.dateFin().isAfter(f.dateDebut().plusYears(10))) {
            throw new IllegalArgumentException("Un contrat ne peut pas durer plus de 10 ans.");
        }
        if (f.prime() == null || !Double.isFinite(f.prime()) || f.prime() <= 0) {
            throw new IllegalArgumentException("La prime annuelle doit être supérieure à zéro.");
        }
        if (f.prime() > PRIME_MAX) {
            throw new IllegalArgumentException("La prime annuelle ne peut pas dépasser 1 000 000 €.");
        }
    }

    /** Garanties cochées ; si aucune n'est cochée, on reprend celles de la formule. */
    private List<Garantie> chargerGaranties(List<Long> ids, TypeAssurance type) {
        if (ids == null || ids.isEmpty()) {
            List<Garantie> parDefaut = new ArrayList<>(type.getGaranties());
            if (parDefaut.isEmpty()) {
                throw new IllegalArgumentException("Veuillez sélectionner au moins une garantie.");
            }
            return parDefaut;
        }
        List<Long> distincts = ids.stream().distinct().toList();
        List<Garantie> garanties = garantieRepository.findAllById(distincts);
        if (garanties.size() != distincts.size()) {
            throw new IllegalArgumentException("Une des garanties sélectionnées n'existe plus.");
        }
        return new ArrayList<>(garanties);
    }

    private double arrondir(Double montant) {
        return Math.round(montant * 100.0) / 100.0;
    }

    private String genererNumero() {
        String numero;
        do {
            numero = "CT-" + LocalDate.now().getYear() + "-"
                    + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        } while (contratRepository.existsByNumeroContrat(numero));
        return numero;
    }
}
