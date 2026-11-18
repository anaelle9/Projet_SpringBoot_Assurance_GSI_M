package com.assurance.util;

import com.assurance.dao.ClientDAO;
import com.assurance.model.Client;
import com.assurance.model.Role;

import java.time.LocalDate;
import java.util.List;

public class TestDAO {
    public static void main(String[] args) {
        System.out.println(">>> Démarrage du test DAO...");

        ClientDAO clientDAO = new ClientDAO();

        // 1. Création d'un nouveau client
        Client nouveauClient = new Client();
        nouveauClient.setNom("Dupont");
        nouveauClient.setPrenom("Alice");
        nouveauClient.setEmail("alice.dupont." + System.currentTimeMillis() + "@email.com"); // Email unique pour éviter les doublons
        nouveauClient.setMotDePasse("Secret123!");
        nouveauClient.setRole(Role.CLIENT);
        nouveauClient.setDateCreation(LocalDate.now());
        nouveauClient.setAdresse("12 rue de la Paix, Paris");
        nouveauClient.setTelephone("0612345678");
        nouveauClient.setNumeroSecuriteSociale("2990175123456");

        // 2. Sauvegarde en BDD
        System.out.println(">>> Enregistrement du client...");
        Client clientEnregistre = clientDAO.save(nouveauClient);
        System.out.println("Client enregistré avec l'ID : " + clientEnregistre.getId());

        // 3. Lecture par ID
        System.out.println(">>> Recherche par ID...");
        Client clientTrouve = clientDAO.findById(clientEnregistre.getId());
        if (clientTrouve != null) {
            System.out.println("Trouvé : " + clientTrouve.getPrenom() + " " + clientTrouve.getNom() 
                    + " (" + clientTrouve.getEmail() + ")");
        }

        // 4. Liste de tous les clients
        System.out.println(">>> Liste des clients en base :");
        List<Client> tousLesClients = clientDAO.findAll();
        for (Client c : tousLesClients) {
            System.out.println(" - ID " + c.getId() + " : " + c.getNom() + " " + c.getPrenom());
        }

        System.out.println(">>> Test DAO validé avec succès !");
        HibernateUtil.shutdown();
    }
}