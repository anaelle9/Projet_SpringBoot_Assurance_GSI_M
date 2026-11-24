package com.assurance.util;

import com.assurance.model.*;
import com.assurance.repository.ContratRepository;
import com.assurance.repository.PaiementRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;


@Component
public class PaiementDataInitializer {

    private static final List<String> CONTRATS_DEMO = List.of("CT-2026-001", "CT-2026-002", "CT-2026-003");

    private final ContratRepository contratRepository;
    private final PaiementRepository paiementRepository;

    public PaiementDataInitializer(ContratRepository contratRepository, PaiementRepository paiementRepository) {
        this.contratRepository = contratRepository;
        this.paiementRepository = paiementRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void initPaiements() {
        LocalDate aujourdHui = LocalDate.now();
        int crees = 0;

        for (Contrat contrat : contratRepository.findAll()) {
            if (!CONTRATS_DEMO.contains(contrat.getNumeroContrat())
                    || paiementRepository.existsByContratId(contrat.getId())) {
                continue;
            }
            // Prime annuelle payée en 12 mensualités, sur toute la durée du contrat
            double mensualite = Math.round(contrat.getPrime() / 12.0 * 100.0) / 100.0;
            LocalDate echeance = contrat.getDateDebut();
            int numero = 1;
            LocalDate derniereEcheancePassee = null;
            while (!echeance.isAfter(aujourdHui)) {
                derniereEcheancePassee = echeance;
                echeance = echeance.plusMonths(1);
            }

            echeance = contrat.getDateDebut();
            while (!echeance.isAfter(contrat.getDateFin())) {
                String id = String.format("PAY-%s-%02d", contrat.getNumeroContrat(), numero);
                Paiement p = new Paiement(id, mensualite, echeance, ModePaiement.PRELEVEMENT, contrat);

                // Échéances passées réglées par prélèvement, sauf la dernière du contrat 001
                // laissée impayée pour illustrer un paiement en retard.
                boolean passee = echeance.isBefore(aujourdHui);
                boolean retardDemo = "CT-2026-001".equals(contrat.getNumeroContrat())
                        && echeance.equals(derniereEcheancePassee);
                if (passee && !retardDemo) {
                    p.validerPaiement();
                    p.setDatePaiement(echeance.atTime(9, 0));
                }
                paiementRepository.save(p);
                crees++;
                numero++;
                echeance = echeance.plusMonths(1);
            }
        }

        if (crees > 0) {
            System.out.println(">>> Échéancier de démonstration généré : " + crees + " paiements.");
        }
    }
}
