
package com.assurance.repository;

import com.assurance.model.Sinistre;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SinistreRepository
        extends JpaRepository<Sinistre, Long> {

    // Recuperer les sinistres d'un client uniquement.
    // On charge aussi le contrat et le type d'assurance
    // pour pouvoir afficher leurs informations.
    @Query("SELECT s FROM Sinistre s "
         + "JOIN FETCH s.contrat c "
         + "JOIN FETCH c.client "
         + "JOIN FETCH c.typeAssurance "
         + "WHERE c.client.id = :clientId "
         + "ORDER BY s.dateDeclaration DESC, s.id DESC")
    List<Sinistre> findByClientIdAvecDetails(
            @Param("clientId") Long clientId);

    // Verifier qu'un numero de sinistre n'existe pas deja.
    boolean existsByNumeroSinistre(String numeroSinistre);
}
