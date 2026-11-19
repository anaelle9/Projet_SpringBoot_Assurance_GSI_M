package com.assurance.util;

import com.assurance.model.*;
import com.assurance.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(UtilisateurRepository utilisateurRepository,
                                   GarantieRepository garantieRepository,
                                   TypeAssuranceRepository typeAssuranceRepository,
                                   ContratRepository contratRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            if (utilisateurRepository.findByEmail("admin@assurance.fr").isPresent()) {
                System.out.println(">>> Les données de test JEE existent déjà : rien à faire.");
                return;
            }

            // 1. Un administrateur (identique au JEE)
            Administrateur admin = new Administrateur("Admin", "Test", "admin@assurance.fr",
                    passwordEncoder.encode("admin"));
            utilisateurRepository.save(admin);

            // 2. Deux agents (identiques au JEE)
            Agent agent1 = new Agent("Dupont", "Jean", "agent1@assurance.fr",
                    passwordEncoder.encode("agent1"), "AG001");
            Agent agent2 = new Agent("Leroy", "Sophie", "agent2@assurance.fr",
                    passwordEncoder.encode("agent2"), "AG002");
            utilisateurRepository.save(agent1);
            utilisateurRepository.save(agent2);

            // 3. Trois clients (identiques au JEE)
            Client client1 = new Client("Durand", "Paul", "client1@assurance.fr",
                    passwordEncoder.encode("client1"),
                    "0601020301", "1 rue de Paris, 75001 Paris", "1800175000001");
            Client client2 = new Client("Martin", "Claire", "client2@assurance.fr",
                    passwordEncoder.encode("client2"),
                    "0601020302", "12 avenue Victor Hugo, 69002 Lyon", "2850269000002");
            Client client3 = new Client("Petit", "Luc", "client3@assurance.fr",
                    passwordEncoder.encode("client3"),
                    "0601020303", "5 place du Marché, 13001 Marseille", "1900113000003");
            client1 = utilisateurRepository.save(client1);
            client2 = utilisateurRepository.save(client2);
            client3 = utilisateurRepository.save(client3);

            // 4. Garanties + Types d'assurance (identiques au JEE)
            Garantie rc = garantieRepository.save(new Garantie(
                    "Responsabilité civile", "Couverture des dommages causés aux tiers", 1000000.0));
            Garantie volIncendie = garantieRepository.save(new Garantie(
                    "Vol et Incendie", "Indemnisation en cas de vol ou d'incendie", 25000.0));
            Garantie assistance = garantieRepository.save(new Garantie(
                    "Assistance 0 km", "Dépannage et remorquage 24h/24", 1500.0));
            Garantie degatEaux = garantieRepository.save(new Garantie(
                    "Dégât des eaux", "Prise en charge des fuites et infiltrations", 30000.0));

            TypeAssurance auto = new TypeAssurance("Auto", "Assurance automobile", 450.0);
            auto.ajouterGarantie(rc);
            auto.ajouterGarantie(volIncendie);
            auto.ajouterGarantie(assistance);
            auto = typeAssuranceRepository.save(auto);

            TypeAssurance habitation = new TypeAssurance("Habitation", "Assurance habitation", 300.0);
            habitation.ajouterGarantie(rc);
            habitation.ajouterGarantie(degatEaux);
            habitation.ajouterGarantie(volIncendie);
            habitation = typeAssuranceRepository.save(habitation);

            // 5. Trois contrats actifs (identiques au JEE)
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

            System.out.println(">>> Données de test JEE migrées : 1 admin, 2 agents, 3 clients, 2 types, 3 contrats.");
        };
    }
}