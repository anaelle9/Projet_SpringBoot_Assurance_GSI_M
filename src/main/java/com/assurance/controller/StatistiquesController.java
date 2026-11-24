
package com.assurance.controller;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.assurance.model.StatutContrat;
import com.assurance.model.StatutPaiement;
import com.assurance.model.StatutSinistre;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StatistiquesController {

    // Permet d'effectuer des requetes JPQL avec Spring Boot.
    // C'est l'equivalent des requetes Hibernate du servlet JEE.
    @PersistenceContext
    private EntityManager entityManager;

    @GetMapping("/agent/statistiques")
    @Transactional(readOnly = true)
    public String afficherStatistiques(Model model) {

        // 1. STATISTIQUES UTILISATEURS

        Long totalClients = entityManager.createQuery(
            "select count(c) from Client c",
            Long.class
        ).getSingleResult();

        Long totalAgents = entityManager.createQuery(
            "select count(a) from Agent a",
            Long.class
        ).getSingleResult();

        // Clients inscrits depuis le debut du mois.
        Long nouveauxClients = entityManager.createQuery(
            "select count(c) from Client c "
            + "where c.dateCreation >= :debut",
            Long.class
        )
        .setParameter("debut", LocalDate.now().withDayOfMonth(1))
        .getSingleResult();


        // 2. CONTRATS

        Long totalContrats = entityManager.createQuery(
            "select count(c) from Contrat c",
            Long.class
        ).getSingleResult();

        // Compter les contrats pour chaque statut.
        Map<String, Long> contratsParStatut = new LinkedHashMap<>();

        for (StatutContrat statut : StatutContrat.values()) {

            Long nombre = entityManager.createQuery(
                "select count(c) from Contrat c "
                + "where c.statut = :statut",
                Long.class
            )
            .setParameter("statut", statut)
            .getSingleResult();

            contratsParStatut.put(statut.name(), nombre);
        }


        // 3. REPARTITION PAR TYPE D'ASSURANCE

        List<Object[]> lignes = entityManager.createQuery(
            "select t.nom, count(c), coalesce(sum(c.prime), 0.0) "
            + "from Contrat c join c.typeAssurance t "
            + "group by t.id, t.nom "
            + "order by count(c) desc",
            Object[].class
        ).getResultList();

        Map<String, Long> contratsParType = new LinkedHashMap<>();
        Map<String, Double> primesParType = new LinkedHashMap<>();

        for (Object[] ligne : lignes) {

            String nomType = (String) ligne[0];
            Long nombre = ((Number) ligne[1]).longValue();
            Double primes = ((Number) ligne[2]).doubleValue();

            contratsParType.put(nomType, nombre);
            primesParType.put(nomType, primes);
        }


        // 4. STATISTIQUES SINISTRES

        Long totalSinistres = entityManager.createQuery(
            "select count(s) from Sinistre s",
            Long.class
        ).getSingleResult();

        Map<String, Long> sinistresParStatut = new LinkedHashMap<>();

        for (StatutSinistre statut : StatutSinistre.values()) {

            Long nombre = entityManager.createQuery(
                "select count(s) from Sinistre s "
                + "where s.statut = :statut",
                Long.class
            )
            .setParameter("statut", statut)
            .getSingleResult();

            sinistresParStatut.put(statut.name(), nombre);
        }


        // 5. STATISTIQUES FINANCIERES

        // Chiffre d'affaires : paiements valides.
        Double chiffreAffaires = entityManager.createQuery(
            "select coalesce(sum(p.montant), 0.0) "
            + "from Paiement p where p.statut = :statut",
            Double.class
        )
        .setParameter("statut", StatutPaiement.VALIDE)
        .getSingleResult();

        // Montant des paiements encore en attente.
        Double paiementsEnAttente = entityManager.createQuery(
            "select coalesce(sum(p.montant), 0.0) "
            + "from Paiement p where p.statut = :statut",
            Double.class
        )
        .setParameter("statut", StatutPaiement.EN_ATTENTE)
        .getSingleResult();

        // Total des primes des contrats actifs.
        Double primesActives = entityManager.createQuery(
            "select coalesce(sum(c.prime), 0.0) "
            + "from Contrat c where c.statut = :statut",
            Double.class
        )
        .setParameter("statut", StatutContrat.ACTIF)
        .getSingleResult();

        // Montants d'indemnisation enregistres dans les sinistres.
        Double totalIndemnisations = entityManager.createQuery(
            "select coalesce(sum(s.montantIndemnisation), 0.0) "
            + "from Sinistre s "
            + "where s.montantIndemnisation is not null",
            Double.class
        ).getSingleResult();

        // Ratio indicatif indemnisation / primes actives.
        double tauxSinistralite = 0.0;

        if (primesActives != null && primesActives > 0) {
            tauxSinistralite =
                totalIndemnisations / primesActives * 100.0;
        }


        // 6. TRANSMETTRE LES DONNEES A LA VUE THYMELEAF

        model.addAttribute("totalClients", totalClients);
        model.addAttribute("nouveauxClients", nouveauxClients);
        model.addAttribute("totalAgents", totalAgents);

        model.addAttribute("totalContrats", totalContrats);
        model.addAttribute("contratsParStatut", contratsParStatut);

        model.addAttribute("contratsParType", contratsParType);
        model.addAttribute("primesParType", primesParType);

        model.addAttribute("totalSinistres", totalSinistres);
        model.addAttribute("sinistresParStatut", sinistresParStatut);

        model.addAttribute("chiffreAffaires", chiffreAffaires);
        model.addAttribute("paiementsEnAttente", paiementsEnAttente);
        model.addAttribute("primesActives", primesActives);
        model.addAttribute("totalIndemnisations",
                           totalIndemnisations);
        model.addAttribute("tauxSinistralite",
                           tauxSinistralite);

        // Afficher templates/agent/statistiques.html
        return "agent/statistiques";
    }
}
