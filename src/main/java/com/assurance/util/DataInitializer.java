package com.assurance.util;

import com.assurance.model.Administrateur;
import com.assurance.model.Agent;
import com.assurance.model.Client;
import com.assurance.model.Role;
import com.assurance.repository.UtilisateurRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (utilisateurRepository.findByEmail("client@assurance.fr").isEmpty()) {
                Client client = new Client();
                client.setNom("Dupont");
                client.setPrenom("Jean");
                client.setEmail("client@assurance.fr");
                client.setMotDePasse(passwordEncoder.encode("1234"));
                client.setRole(Role.CLIENT);
                utilisateurRepository.save(client);
            }

            if (utilisateurRepository.findByEmail("agent@assurance.fr").isEmpty()) {
                Agent agent = new Agent();
                agent.setNom("Martin");
                agent.setPrenom("Sophie");
                agent.setEmail("agent@assurance.fr");
                agent.setMotDePasse(passwordEncoder.encode("1234"));
                agent.setRole(Role.AGENT);
                utilisateurRepository.save(agent);
            }

            if (utilisateurRepository.findByEmail("admin@assurance.fr").isEmpty()) {
                Administrateur admin = new Administrateur();
                admin.setNom("Admin");
                admin.setPrenom("Super");
                admin.setEmail("admin@assurance.fr");
                admin.setMotDePasse(passwordEncoder.encode("1234"));
                admin.setRole(Role.ADMIN);
                utilisateurRepository.save(admin);
            }

            System.out.println(">>> Comptes de test vérifiés / créés avec succès !");
        };
    }
}