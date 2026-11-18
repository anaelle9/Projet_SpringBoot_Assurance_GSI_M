package com.assurance.dao;

import com.assurance.model.Client;
import com.assurance.model.Contrat;
import com.assurance.model.Garantie;
import com.assurance.model.StatutContrat;
import com.assurance.model.TypeAssurance;

import java.time.LocalDate;
import java.util.List;

public class TestContratsDAO {

    private static int ok = 0;
    private static int ko = 0;

    private static void check(String label, boolean condition) {
        if (condition) {
            ok++;
            System.out.println("  [OK] " + label);
        } else {
            ko++;
            System.err.println("  [ECHEC] " + label);
        }
    }

    public static void main(String[] args) {
        ClientDAO clientDAO = new ClientDAO();
        TypeAssuranceDAO typeDAO = new TypeAssuranceDAO();
        GarantieDAO garantieDAO = new GarantieDAO();
        ContratDAO contratDAO = new ContratDAO();

        // Suffixe unique pour pouvoir relancer le test
        long ts = System.currentTimeMillis();

        System.out.println("=== TEST 1 : Création des garanties ===");
        Garantie gVol = garantieDAO.save(new Garantie("Vol " + ts, "Couverture vol du véhicule", 15000.0));
        Garantie gIncendie = garantieDAO.save(new Garantie("Incendie " + ts, "Couverture incendie", 20000.0));
        Garantie gBris = garantieDAO.save(new Garantie("Bris de glace " + ts, "Pare-brise et vitres", 1500.0));
        check("Garanties persistées (ids générés)",
                gVol.getId() != null && gIncendie.getId() != null && gBris.getId() != null);

        System.out.println("=== TEST 2 : Création d'un type d'assurance avec garanties ===");
        TypeAssurance auto = new TypeAssurance("Auto " + ts, "Assurance automobile tous risques", 450.0);
        auto.ajouterGarantie(gVol);
        auto.ajouterGarantie(gIncendie);
        auto.ajouterGarantie(gBris);
        typeDAO.save(auto);
        check("TypeAssurance persisté", auto.getId() != null);

        TypeAssurance typeRecharge = typeDAO.findByIdWithGaranties(auto.getId());
        check("findByIdWithGaranties -> 3 garanties",
                typeRecharge != null && typeRecharge.getGaranties().size() == 3);
        check("findByNom (type)", typeDAO.findByNom("Auto " + ts).isPresent());

        System.out.println("=== TEST 3 : findGarantiesByType ===");
        List<Garantie> garantiesAuto = garantieDAO.findGarantiesByType(auto.getId());
        check("findGarantiesByType -> 3 garanties", garantiesAuto.size() == 3);

        System.out.println("=== TEST 4 : Création d'un client ===");
        Client client = new Client("Martin", "Claire", "client." + ts + "@assurance.fr",
                "Client123!", "0600000000", "10 rue de Paris", "SS-" + ts);
        clientDAO.save(client);
        check("Client persisté", client.getId() != null);

        System.out.println("=== TEST 5 : Contrat rattaché à un client et un type existants ===");
        // On recharge client et type depuis la base pour simuler des entités existantes
        Client clientExistant = clientDAO.findById(client.getId());
        TypeAssurance typeExistant = typeDAO.findById(auto.getId());

        Contrat contrat = new Contrat("CTR-" + ts, LocalDate.now().minusDays(1),
                LocalDate.now().plusYears(1), 520.0, clientExistant, typeExistant);
        contrat.getGaranties().add(gVol);
        contrat.getGaranties().add(gBris);
        contrat.activer();
        contratDAO.save(contrat);
        check("Contrat persisté", contrat.getId() != null);

        Contrat contratEnAttente = new Contrat("CTR-ATT-" + ts, LocalDate.now(),
                LocalDate.now().plusYears(1), 300.0, clientExistant, typeExistant);
        contratDAO.save(contratEnAttente);

        Contrat detail = contratDAO.findByIdWithDetails(contrat.getId());
        check("Contrat -> bon client", detail != null && detail.getClient().getId().equals(client.getId()));
        check("Contrat -> bon type", detail != null && detail.getTypeAssurance().getId().equals(auto.getId()));
        check("Contrat -> 2 garanties", detail != null && detail.getGaranties().size() == 2);
        check("Contrat -> statut ACTIF", detail != null && detail.getStatut() == StatutContrat.ACTIF);
        check("findByNumero", contratDAO.findByNumero("CTR-" + ts).isPresent());
        check("GarantieDAO.findByContratId -> 2", garantieDAO.findByContratId(contrat.getId()).size() == 2);

        System.out.println("=== TEST 6 : findByClientId ===");
        List<Contrat> contratsClient = contratDAO.findByClientId(client.getId());
        check("findByClientId -> 2 contrats", contratsClient.size() == 2);

        System.out.println("=== TEST 7 : findContratsActifs ===");
        List<Contrat> actifs = contratDAO.findContratsActifs();
        boolean contient = actifs.stream().anyMatch(c -> c.getId().equals(contrat.getId()));
        boolean exclut = actifs.stream().noneMatch(c -> c.getId().equals(contratEnAttente.getId()));
        check("Le contrat actif est retourné", contient);
        check("Le contrat EN_ATTENTE est exclu", exclut);
        check("findContratsActifsByClientId -> 1",
                contratDAO.findContratsActifsByClientId(client.getId()).size() == 1);

        System.out.println("=== TEST 8 : Mise à jour (résiliation) ===");
        Contrat aResilier = contratDAO.findById(contrat.getId());
        aResilier.resilier();
        contratDAO.update(aResilier);
        check("Statut RESILIE en base",
                contratDAO.findById(contrat.getId()).getStatut() == StatutContrat.RESILIE);

        System.out.println("=== Nettoyage ===");
        contratDAO.deleteById(contrat.getId());
        contratDAO.deleteById(contratEnAttente.getId());
        check("Contrats supprimés", contratDAO.findById(contrat.getId()) == null);

        System.out.println();
        System.out.println("Résultat : " + ok + " OK, " + ko + " ECHEC(S)");
    }
}
