package com.assurance.repository;

import com.assurance.model.Garantie;
import com.assurance.model.TypeAssurance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GarantieRepository extends JpaRepository<Garantie, Long> {

    List<Garantie> findAllByOrderByNomAsc();

    // Nombre de contrats qui utilisent cette garantie.
    @Query("SELECT COUNT(c) FROM Contrat c JOIN c.garanties g WHERE g.id = :garantieId")
    long compterContratsUtilisant(@Param("garantieId") Long garantieId);

    // Types d'assurance (formules) qui proposent cette garantie.
    @Query("SELECT t FROM TypeAssurance t JOIN t.garanties g WHERE g.id = :garantieId")
    List<TypeAssurance> typesProposant(@Param("garantieId") Long garantieId);
}
