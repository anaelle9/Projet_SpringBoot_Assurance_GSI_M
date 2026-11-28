package com.assurance.service;

import com.assurance.model.*;
import com.assurance.repository.PaiementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Échéancier des contrats : la prime annuelle est payée en mensualités (prime / 12).
 *
 * Règles :
 * - un contrat ACTIF ou SUSPENDU possède une échéance par mois, de sa date de début à sa date de fin ;
 * - la synchronisation est idempotente : elle complète les mois manquants, retire les échéances
 *   EN_ATTENTE hors période et met à jour le montant des échéances EN_ATTENTE automatiques
 *   (utile après un renouvellement ou une modification de la prime / des dates) ;
 * - les paiements déjà VALIDE ou saisis manuellement par un agent ne sont jamais modifiés.
 */
@Service
public class EcheancierService {

    /** Préfixe des paiements saisis à la main par un agent (jamais recalculés). */
    public static final String PREFIXE_MANUEL = "MAN-";
    private static final String PREFIXE_AUTO = "ECH-";
    private static final DateTimeFormatter FORMAT_MOIS = DateTimeFormatter.ofPattern("yyyyMM");

    private final PaiementRepository paiementRepository;

    public EcheancierService(PaiementRepository paiementRepository) {
        this.paiementRepository = paiementRepository;
    }

    public static double calculerMensualite(Double primeAnnuelle) {
        return Math.round(primeAnnuelle / 12.0 * 100.0) / 100.0;
    }

    /**
     * Met l'échéancier du contrat en cohérence avec ses dates et sa prime.
     * Ne fait rien si le contrat n'est ni ACTIF ni SUSPENDU.
     * @return le nombre d'échéances créées
     */
    @Transactional
    public int synchroniser(Contrat contrat) {
        if (contrat.getId() == null
                || (contrat.getStatut() != StatutContrat.ACTIF && contrat.getStatut() != StatutContrat.SUSPENDU)) {
            return 0;
        }
        double mensualite = calculerMensualite(contrat.getPrime());
        LocalDate debut = contrat.getDateDebut();
        LocalDate fin = contrat.getDateFin();

        List<Paiement> existants = paiementRepository.findByContratIdOrderByDateEcheanceAsc(contrat.getId());

        // 1. Échéances automatiques en attente : hors période -> supprimées, sinon montant mis à jour.
        for (Paiement p : existants) {
            if (p.getStatut() != StatutPaiement.EN_ATTENTE || estManuel(p)) {
                continue;
            }
            boolean horsPeriode = p.getDateEcheance().isBefore(debut) || !p.getDateEcheance().isBefore(fin);
            if (horsPeriode) {
                paiementRepository.delete(p);
            } else if (!p.getMontant().equals(mensualite)) {
                p.setMontant(mensualite);
                paiementRepository.save(p);
            }
        }

        // 2. Mois déjà couverts par une échéance automatique conservée.
        Set<YearMonth> moisCouverts = paiementRepository.findByContratIdOrderByDateEcheanceAsc(contrat.getId())
                .stream()
                .filter(p -> !estManuel(p))
                .map(p -> YearMonth.from(p.getDateEcheance()))
                .collect(Collectors.toSet());

        // 3. Création des mois manquants.
        int crees = 0;
        for (LocalDate echeance = debut; echeance.isBefore(fin); echeance = echeance.plusMonths(1)) {
            YearMonth mois = YearMonth.from(echeance);
            if (moisCouverts.contains(mois)) {
                continue;
            }
            String identifiant = PREFIXE_AUTO + contrat.getNumeroContrat() + "-" + mois.format(FORMAT_MOIS);
            if (paiementRepository.existsByIdentifiantTransaction(identifiant)) {
                continue;
            }
            paiementRepository.save(new Paiement(identifiant, mensualite, echeance, ModePaiement.PRELEVEMENT, contrat));
            moisCouverts.add(mois);
            crees++;
        }
        return crees;
    }

    /**
     * Après une résiliation : les échéances automatiques futures encore en attente n'ont plus lieu d'être.
     * Les échéances passées impayées restent dues.
     */
    @Transactional
    public int annulerEcheancesFutures(Contrat contrat) {
        LocalDate aujourdHui = LocalDate.now();
        List<Paiement> aSupprimer = paiementRepository.findByContratIdOrderByDateEcheanceAsc(contrat.getId())
                .stream()
                .filter(p -> p.getStatut() == StatutPaiement.EN_ATTENTE
                        && !estManuel(p)
                        && p.getDateEcheance().isAfter(aujourdHui))
                .toList();
        paiementRepository.deleteAll(aSupprimer);
        return aSupprimer.size();
    }

    private boolean estManuel(Paiement p) {
        return p.getIdentifiantTransaction() != null && p.getIdentifiantTransaction().startsWith(PREFIXE_MANUEL);
    }
}
