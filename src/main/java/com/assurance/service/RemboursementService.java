
package com.assurance.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.assurance.model.Remboursement;
import com.assurance.model.Sinistre;
import com.assurance.model.StatutRemboursement;
import com.assurance.model.StatutSinistre;

import com.assurance.repository.RemboursementRepository;
import com.assurance.repository.SinistreRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Service
public class RemboursementService {

    private final RemboursementRepository remboursementRepository;
    private final SinistreRepository sinistreRepository;

    @PersistenceContext
    private EntityManager entityManager;

    // Injection des repositories par Spring Boot.
    public RemboursementService(
            RemboursementRepository remboursementRepository,
            SinistreRepository sinistreRepository) {

        this.remboursementRepository = remboursementRepository;
        this.sinistreRepository = sinistreRepository;
    }

    // Liste des sinistres acceptes qui n'ont pas
    // encore de remboursement.
    @Transactional(readOnly = true)
    public List<Sinistre> listerSinistresARembourser() {

        return entityManager.createQuery(
            "SELECT s FROM Sinistre s "
            + "JOIN FETCH s.contrat c "
            + "JOIN FETCH c.client "
            + "WHERE s.statut = :statut "
            + "AND NOT EXISTS ("
            + "SELECT r.id FROM Remboursement r "
            + "WHERE r.sinistre = s"
            + ") "
            + "ORDER BY s.dateDeclaration DESC",
            Sinistre.class
        )
        .setParameter("statut", StatutSinistre.ACCEPTE)
        .getResultList();
    }

    // Historique de tous les remboursements.
    @Transactional(readOnly = true)
    public List<Remboursement> listerRemboursements() {

        return remboursementRepository.findAllAvecDetails();
    }

    // Creer un remboursement en attente.
    @Transactional
    public Remboursement creerRemboursement(
            Long sinistreId,
            BigDecimal montant) {

        if (sinistreId == null) {
            throw new IllegalArgumentException(
                "Veuillez choisir un sinistre."
            );
        }

        if (montant == null
                || montant.signum() <= 0
                || montant.scale() > 2
                || montant.precision() - montant.scale() > 10) {

            throw new IllegalArgumentException(
                "Le montant doit etre positif, avec au maximum "
                + "deux decimales et dix chiffres avant la virgule."
            );
        }

        // Retrouver le sinistre dans la base.
        Sinistre sinistre = sinistreRepository
            .findById(sinistreId)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Sinistre introuvable."
                )
            );

        // Le dossier doit avoir ete accepte par un agent.
        if (sinistre.getStatut() != StatutSinistre.ACCEPTE) {
            throw new IllegalArgumentException(
                "Seul un sinistre accepte peut etre rembourse."
            );
        }

        // Un seul remboursement par sinistre.
        if (remboursementRepository
                .existsBySinistreId(sinistreId)) {

            throw new IllegalArgumentException(
                "Ce sinistre possede deja un remboursement."
            );
        }

        // Creation de l'operation en attente.
        Remboursement remboursement = new Remboursement(
            sinistre,
            montant.setScale(2, RoundingMode.UNNECESSARY)
        );

        return remboursementRepository.save(remboursement);
    }

    // Marquer le remboursement comme verse.
    @Transactional
    public void confirmerVersement(Long remboursementId) {

        if (remboursementId == null) {
            throw new IllegalArgumentException(
                "Identifiant de remboursement manquant."
            );
        }

        Remboursement remboursement = remboursementRepository
            .findById(remboursementId)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Remboursement introuvable."
                )
            );

        // On interdit une deuxieme confirmation.
        if (remboursement.getStatut()
                != StatutRemboursement.EN_ATTENTE) {

            throw new IllegalArgumentException(
                "Ce remboursement est deja verse."
            );
        }

        Sinistre sinistre = remboursement.getSinistre();

        if (sinistre.getStatut() != StatutSinistre.ACCEPTE) {
            throw new IllegalArgumentException(
                "Le sinistre n'est plus dans l'etat ACCEPTE."
            );
        }

        // 1. Confirmer le versement dans notre application.
        remboursement.confirmerVersement();

        // 2. Mettre a jour le montant indemnise du sinistre.
        sinistre.setMontantIndemnisation(
            remboursement.getMontant().doubleValue()
        );

        // 3. Passer le sinistre au statut INDEMNISE.
        sinistre.setStatut(StatutSinistre.INDEMNISE);

        // Les deux modifications sont enregistrees
        // ensemble grace a @Transactional.
    }
}
