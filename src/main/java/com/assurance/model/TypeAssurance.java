package com.assurance.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

@Entity
@Table(name = "types_assurance")
public class TypeAssurance implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Double prixDeBase;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "type_assurance_garanties",
        joinColumns = @JoinColumn(name = "type_assurance_id"),
        inverseJoinColumns = @JoinColumn(name = "garantie_id")
    )
    private List<Garantie> garanties = new ArrayList<>();

    public TypeAssurance() {
    }

    public TypeAssurance(String nom, String description, Double prixDeBase) {
        this.nom = nom;
        this.description = description;
        this.prixDeBase = prixDeBase;
    }

    // Méthodes métier du diagramme
    public void ajouterGarantie(Garantie g) {
        if (g != null && !this.garanties.contains(g)) {
            this.garanties.add(g);
        }
    }

    public void retirerGarantie(Garantie g) {
        if (g != null) {
            this.garanties.remove(g);
        }
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getPrixDeBase() { return prixDeBase; }
    public void setPrixDeBase(Double prixDeBase) { this.prixDeBase = prixDeBase; }

    public List<Garantie> getGaranties() { return garanties; }
    public void setGaranties(List<Garantie> garanties) { this.garanties = garanties; }
}