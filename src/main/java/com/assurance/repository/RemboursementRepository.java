
package com.assurance.repository;

import com.assurance.model.Remboursement;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RemboursementRepository
        extends JpaRepository<Remboursement, Long> {

    // Evite de creer plusieurs remboursements
    // pour un meme sinistre.
    boolean existsBySinistreId(Long sinistreId);

    // Charger les remboursements avec les informations
    // du sinistre, du contrat et du client.
    @Query("SELECT r FROM Remboursement r "
         + "JOIN FETCH r.sinistre s "
         + "JOIN FETCH s.contrat c "
         + "JOIN FETCH c.client "
         + "ORDER BY r.dateCreation DESC, r.id DESC")
    List<Remboursement> findAllAvecDetails();
}
