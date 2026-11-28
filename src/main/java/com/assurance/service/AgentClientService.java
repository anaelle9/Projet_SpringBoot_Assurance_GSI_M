package com.assurance.service;

import com.assurance.model.*;
import com.assurance.repository.ClientRepository;
import com.assurance.repository.ContratRepository;
import com.assurance.repository.PaiementRepository;
import com.assurance.repository.SinistreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Espace agent : consultation du portefeuille clients. */
@Service
public class AgentClientService {

    private final ClientRepository clientRepository;
    private final ContratRepository contratRepository;
    private final SinistreRepository sinistreRepository;
    private final PaiementRepository paiementRepository;

    public AgentClientService(ClientRepository clientRepository,
                              ContratRepository contratRepository,
                              SinistreRepository sinistreRepository,
                              PaiementRepository paiementRepository) {
        this.clientRepository = clientRepository;
        this.contratRepository = contratRepository;
        this.sinistreRepository = sinistreRepository;
        this.paiementRepository = paiementRepository;
    }

    /** Une ligne de la liste des clients. */
    public record LigneClient(Client client, long nbContrats, long nbContratsActifs) {}

    /** Tout ce que l'agent voit sur la fiche d'un client. */
    public record FicheClient(Client client,
                              List<Contrat> contrats,
                              List<Sinistre> sinistres,
                              List<Paiement> paiements,
                              double totalPaye,
                              double resteAPayer,
                              long nbRetards) {}

    @Transactional(readOnly = true)
    public List<LigneClient> lister(String q) {
        List<Client> clients = (q == null || q.isBlank())
                ? clientRepository.findAllByOrderByNomAscPrenomAsc()
                : clientRepository.rechercher(q.trim());

        Map<Long, List<Contrat>> contratsParClient = contratRepository.findAllWithDetails().stream()
                .collect(Collectors.groupingBy(c -> c.getClient().getId()));

        return clients.stream().map(cl -> {
            List<Contrat> contrats = contratsParClient.getOrDefault(cl.getId(), List.of());
            long actifs = contrats.stream().filter(c -> c.getStatut() == StatutContrat.ACTIF).count();
            return new LigneClient(cl, contrats.size(), actifs);
        }).toList();
    }

    @Transactional(readOnly = true)
    public FicheClient fiche(Long clientId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client introuvable."));
        List<Paiement> paiements = paiementRepository.findByClientIdWithDetails(clientId);
        LocalDate aujourdHui = LocalDate.now();

        double totalPaye = paiements.stream().filter(p -> p.getStatut() == StatutPaiement.VALIDE)
                .mapToDouble(Paiement::getMontant).sum();
        double reste = paiements.stream().filter(p -> p.getStatut() == StatutPaiement.EN_ATTENTE)
                .mapToDouble(Paiement::getMontant).sum();
        long retards = paiements.stream()
                .filter(p -> p.getStatut() == StatutPaiement.EN_ATTENTE && p.getDateEcheance().isBefore(aujourdHui))
                .count();

        return new FicheClient(client,
                contratRepository.findByClientIdWithDetails(clientId),
                sinistreRepository.findByClientIdAvecDetails(clientId),
                paiements, totalPaye, reste, retards);
    }
}
