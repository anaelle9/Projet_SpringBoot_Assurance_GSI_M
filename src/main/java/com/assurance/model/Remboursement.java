
package com.assurance.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "remboursements")
public class Remboursement implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Un sinistre ne peut avoir qu'un seul remboursement.
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sinistre_id",
                nullable = false,
                unique = true)
    private Sinistre sinistre;

    // BigDecimal evite les erreurs d'arrondi
    // pour les montants financiers.
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutRemboursement statut;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    // Renseignee lorsque le versement est confirme.
    private LocalDateTime dateVersement;

    // Constructeur obligatoire pour Hibernate.
    public Remboursement() {
        this.statut = StatutRemboursement.EN_ATTENTE;
        this.dateCreation = LocalDateTime.now();
    }

    // Constructeur utilise lors de la creation.
    public Remboursement(Sinistre sinistre,
                         BigDecimal montant) {
        this();
        this.sinistre = sinistre;
        this.montant = montant;
    }

    // Confirmer manuellement le versement.
    public void confirmerVersement() {
        this.statut = StatutRemboursement.VERSE;
        this.dateVersement = LocalDateTime.now();
    }

    // Getters et setters complets
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Sinistre getSinistre() {
        return sinistre;
    }

    public void setSinistre(Sinistre sinistre) {
        this.sinistre = sinistre;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public StatutRemboursement getStatut() {
        return statut;
    }

    public void setStatut(StatutRemboursement statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateVersement() {
        return dateVersement;
    }

    public void setDateVersement(LocalDateTime dateVersement) {
        this.dateVersement = dateVersement;
    }
}
