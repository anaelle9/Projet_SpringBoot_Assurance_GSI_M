
package com.assurance.util;

import java.time.LocalDate;
import java.util.List;

import com.assurance.dao.ContratDAO;
import com.assurance.dao.SinistreDAO;
import com.assurance.dao.PaiementDAO;
import com.assurance.model.*;

public class TestSinistresPaiementsDAO {

    public static void main(String[] args) {

        ContratDAO contratDAO = new ContratDAO();
        SinistreDAO sinistreDAO = new SinistreDAO();
        PaiementDAO paiementDAO = new PaiementDAO();

        // 1. Recuperer un contrat existant
        List<Contrat> contrats = contratDAO.findAll();

        if (contrats.isEmpty()) {
            System.out.println("Erreur : aucun contrat !");
            HibernateUtil.shutdown();
            return;
        }

        Contrat contrat = contrats.get(0);

        // 2. Creer un sinistre
        Sinistre sinistre = new Sinistre(
            "SIN-TEST-" + System.currentTimeMillis(),
            LocalDate.now(),
            TypeSinistre.ACCIDENT,
            "Accident de voiture test",
            1500.0,
            contrat
        );

        sinistreDAO.save(sinistre);
        System.out.println("Sinistre cree : " + sinistre.getId());

        // 3. Rechercher les sinistres declares
        List<Sinistre> sinistres =
            sinistreDAO.findByStatut(StatutSinistre.DECLARE);

        System.out.println("Sinistres declares : "
                + sinistres.size());

        // 4. Rechercher les sinistres du contrat
        List<Sinistre> sinistresContrat =
            sinistreDAO.findByContratId(contrat.getId());

        System.out.println("Sinistres du contrat : "
                + sinistresContrat.size());

        // 5. Creer un paiement
        Paiement paiement = new Paiement(
            "PAY-TEST-" + System.currentTimeMillis(),
            250.0,
            LocalDate.now().plusMonths(1),
            ModePaiement.CARTE_BANCAIRE,
            contrat
        );

        paiementDAO.save(paiement);
        System.out.println("Paiement cree : " + paiement.getId());

        // 6. Rechercher les paiements en attente
        List<Paiement> paiements =
            paiementDAO.findPaiementsEnAttente();

        System.out.println("Paiements en attente : "
                + paiements.size());

        // 7. Rechercher les paiements du contrat
        List<Paiement> paiementsContrat =
            paiementDAO.findByContratId(contrat.getId());

        System.out.println("Paiements du contrat : "
                + paiementsContrat.size());

        System.out.println("FIN DES TESTS");

        HibernateUtil.shutdown();
    }
}
