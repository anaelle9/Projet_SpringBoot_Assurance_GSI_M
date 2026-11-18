package com.assurance.model;

import java.io.Serializable;
import jakarta.persistence.*;

@Entity
@Table(name = "garanties")
public class Garantie implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Double montantPlafond;

    public Garantie() {
    }

    public Garantie(String nom, String description, Double montantPlafond) {
        this.nom = nom;
        this.description = description;
        this.montantPlafond = montantPlafond;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getMontantPlafond() { return montantPlafond; }
    public void setMontantPlafond(Double montantPlafond) { this.montantPlafond = montantPlafond; }
}