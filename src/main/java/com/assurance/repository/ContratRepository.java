package com.assurance.repository;

import com.assurance.model.Contrat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContratRepository extends JpaRepository<Contrat, Long> {

    @Query("SELECT DISTINCT c FROM Contrat c " +
           "JOIN FETCH c.client cl " +
           "JOIN FETCH c.typeAssurance t " +
           "LEFT JOIN FETCH c.garanties " +
           "WHERE cl.id = :clientId ORDER BY c.id DESC")
    List<Contrat> findByClientIdWithDetails(@Param("clientId") Long clientId);

    @Query("SELECT DISTINCT c FROM Contrat c " +
           "JOIN FETCH c.client cl " +
           "JOIN FETCH c.typeAssurance t " +
           "LEFT JOIN FETCH c.garanties " +
           "WHERE c.id = :id")
    Optional<Contrat> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT DISTINCT c FROM Contrat c " +
           "JOIN FETCH c.client cl " +
           "JOIN FETCH c.typeAssurance t " +
           "LEFT JOIN FETCH c.garanties " +
           "ORDER BY c.id DESC")
    List<Contrat> findAllWithDetails();

    @Query("SELECT DISTINCT c FROM Contrat c " +
           "JOIN FETCH c.client cl " +
           "JOIN FETCH c.typeAssurance t " +
           "LEFT JOIN FETCH c.garanties " +
           "WHERE LOWER(c.numeroContrat) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(cl.nom) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(cl.prenom) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(cl.email) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "ORDER BY c.id DESC")
    List<Contrat> rechercher(@Param("q") String q);

    boolean existsByNumeroContrat(String numeroContrat);
}