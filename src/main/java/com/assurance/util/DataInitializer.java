package com.assurance.util;

import com.assurance.model.*;
import com.assurance.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(UtilisateurRepository utilisateurRepository,
                                   GarantieRepository garantieRepository,
                                   TypeAssuranceRepository typeAssuranceRepository,
                                   ContratRepository contratRepository,
                                   PasswordEncoder passwordEncoder,
                                   TransactionTemplate transactionTemplate) {
        return args -> transactionTemplate.executeWithoutResult(status -> {
            // 1. Création ou récupération des 6 garanties séparées (idempotent)
            Garantie rc = getOrCreateGarantie(garantieRepository,
                    "Responsabilité civile", "Couverture des dommages causés aux tiers", 1000000.0);
            Garantie vol = getOrCreateGarantie(garantieRepository,
                    "Vol", "Indemnisation en cas de vol ou cambriolage", 25000.0);
            Garantie incendie = getOrCreateGarantie(garantieRepository,
                    "Incendie", "Couverture des dommages liés au feu et aux explosions", 50000.0);
            Garantie accident = getOrCreateGarantie(garantieRepository,
                    "Accident", "Prise en charge des dommages corporels et matériels suite à un accident", 100000.0);
            Garantie degatEaux = getOrCreateGarantie(garantieRepository,
                    "Dégâts des eaux", "Prise en charge des fuites, ruptures de canalisations et infiltrations", 30000.0);
            Garantie assistance = getOrCreateGarantie(garantieRepository,
                    "Assistance", "Dépannage, remorquage et rapatriement 24h/24", 1500.0);

            // 2. Création ou récupération des 5 types d'assurance (idempotent)
            TypeAssurance auto = getOrCreateType(typeAssuranceRepository,
                    "Auto", "Assurance automobile tous risques et tiers", 450.0,
                    rc, vol, incendie, accident, assistance);
            TypeAssurance habitation = getOrCreateType(typeAssuranceRepository,
                    "Habitation", "Assurance multirisque habitation", 300.0,
                    rc, degatEaux, vol, incendie);
            getOrCreateType(typeAssuranceRepository,
                    "Santé", "Complémentaire santé et frais médicaux", 600.0,
                    accident, assistance);
            getOrCreateType(typeAssuranceRepository,
                    "Voyage", "Couverture internationale, annulation et rapatriement", 120.0,
                    assistance, accident, vol);
            getOrCreateType(typeAssuranceRepository,
                    "Professionnelle", "Protection de l'activité et des locaux professionnels", 850.0,
                    rc, incendie, vol, degatEaux);

            if (utilisateurRepository.findByEmail("admin@assurance.fr").isPresent()) {
                System.out.println(">>> Données de test déjà présentes (5 types et 6 garanties vérifiés).");
                return;
            }

            // 3. Un administrateur
            Administrateur admin = new Administrateur("Admin", "Test", "admin@assurance.fr",
                    passwordEncoder.encode("admin"));
            utilisateurRepository.save(admin);

            // 4. Deux agents
            Agent agent1 = new Agent("Dupont", "Jean", "agent1@assurance.fr",
                    passwordEncoder.encode("agent1"), "AG001");
            Agent agent2 = new Agent("Leroy", "Sophie", "agent2@assurance.fr",
                    passwordEncoder.encode("agent2"), "AG002");
            utilisateurRepository.save(agent1);
            utilisateurRepository.save(agent2);

            // 5. Trois clients
            Client client1 = utilisateurRepository.save(new Client("Durand", "Paul", "client1@assurance.fr",
                    passwordEncoder.encode("client1"),
                    "0601020301", "1 rue de Paris, 75001 Paris", "1800175000001"));
            Client client2 = utilisateurRepository.save(new Client("Martin", "Claire", "client2@assurance.fr",
                    passwordEncoder.encode("client2"),
                    "0601020302", "12 avenue Victor Hugo, 69002 Lyon", "2850269000002"));
            Client client3 = utilisateurRepository.save(new Client("Petit", "Luc", "client3@assurance.fr",
                    passwordEncoder.encode("client3"),
                    "0601020303", "5 place du Marché, 13001 Marseille", "1900113000003"));

            // 6. Trois contrats actifs
            Contrat contrat1 = new Contrat("CT-2026-001", LocalDate.of(2026, 1, 1), LocalDate.of(2027, 12, 31),
                    450.0, client1, auto);
            contrat1.setStatut(StatutContrat.ACTIF);
            contrat1.getGaranties().addAll(auto.getGaranties());
            contratRepository.save(contrat1);

            Contrat contrat2 = new Contrat("CT-2026-002", LocalDate.of(2026, 1, 1), LocalDate.of(2027, 12, 31),
                    300.0, client2, habitation);
            contrat2.setStatut(StatutContrat.ACTIF);
            contrat2.getGaranties().addAll(habitation.getGaranties());
            contratRepository.save(contrat2);

            Contrat contrat3 = new Contrat("CT-2026-003", LocalDate.of(2026, 3, 1), LocalDate.of(2027, 2, 28),
                    450.0, client3, auto);
            contrat3.setStatut(StatutContrat.ACTIF);
            contrat3.getGaranties().addAll(auto.getGaranties());
            contratRepository.save(contrat3);

            System.out.println(">>> Données initialisées : 1 admin, 2 agents, 3 clients, 5 types, 6 garanties, 3 contrats.");
        });
    }

    private Garantie getOrCreateGarantie(GarantieRepository repo, String nom, String description, double plafond) {
        return repo.findAll().stream()
                .filter(g -> g.getNom() != null && g.getNom().equalsIgnoreCase(nom))
                .findFirst()
                .orElseGet(() -> repo.save(new Garantie(nom, description, plafond)));
    }

    private TypeAssurance getOrCreateType(TypeAssuranceRepository repo, String nom, String description,
                                          double prixBase, Garantie... garanties) {
        TypeAssurance type = repo.findAll().stream()
                .filter(t -> t.getNom() != null && t.getNom().equalsIgnoreCase(nom))
                .findFirst()
                .orElseGet(() -> new TypeAssurance(nom, description, prixBase));

        for (Garantie g : garanties) {
            boolean dejaPresente = type.getGaranties().stream()
                    .anyMatch(existing -> existing.getId() != null && existing.getId().equals(g.getId()));
            if (!dejaPresente) {
                type.ajouterGarantie(g);
            }
        }
        return repo.save(type);
    }
}