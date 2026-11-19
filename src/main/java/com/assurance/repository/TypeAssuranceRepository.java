package com.assurance.repository;

import com.assurance.model.TypeAssurance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TypeAssuranceRepository extends JpaRepository<TypeAssurance, Long> {
}