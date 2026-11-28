package com.assurance.repository;

import com.assurance.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

    List<Client> findAllByOrderByNomAscPrenomAsc();

    @Query("SELECT c FROM Client c " +
           "WHERE LOWER(c.nom) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(c.prenom) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(c.email) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR c.telephone LIKE CONCAT('%', :q, '%') " +
           "ORDER BY c.nom, c.prenom")
    List<Client> rechercher(@Param("q") String q);
}
