package com.assurance.repository;

import com.assurance.model.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    @Query("SELECT p FROM Paiement p " +
           "JOIN FETCH p.contrat c " +
           "JOIN FETCH c.client cl " +
           "JOIN FETCH c.typeAssurance t " +
           "WHERE cl.id = :clientId " +
           "ORDER BY p.dateEcheance DESC, p.id DESC")
    List<Paiement> findByClientIdWithDetails(@Param("clientId") Long clientId);

    @Query("SELECT p FROM Paiement p " +
           "JOIN FETCH p.contrat c " +
           "JOIN FETCH c.client cl " +
           "JOIN FETCH c.typeAssurance t " +
           "WHERE p.id = :id")
    Optional<Paiement> findByIdWithDetails(@Param("id") Long id);

    // Tous les paiements (espace agent), les plus récents d'abord.
    @Query("SELECT p FROM Paiement p " +
           "JOIN FETCH p.contrat c " +
           "JOIN FETCH c.client cl " +
           "JOIN FETCH c.typeAssurance t " +
           "ORDER BY p.dateEcheance DESC, p.id DESC")
    List<Paiement> findAllWithDetails();

    // Recherche agent : N° contrat, référence, nom / prénom / email client.
    @Query("SELECT p FROM Paiement p " +
           "JOIN FETCH p.contrat c " +
           "JOIN FETCH c.client cl " +
           "JOIN FETCH c.typeAssurance t " +
           "WHERE LOWER(c.numeroContrat) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(p.identifiantTransaction) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(cl.nom) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(cl.prenom) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(cl.email) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "ORDER BY p.dateEcheance DESC, p.id DESC")
    List<Paiement> rechercher(@Param("q") String q);

    List<Paiement> findByContratIdOrderByDateEcheanceAsc(Long contratId);

    boolean existsByContratId(Long contratId);

    boolean existsByIdentifiantTransaction(String identifiantTransaction);
}
