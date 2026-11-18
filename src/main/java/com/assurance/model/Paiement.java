package com.assurance.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "paiements")
public class Paiement implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String identifiantTransaction;

    @Column(nullable = false)
    private Double montant;

    private LocalDateTime datePaiement;

    @Column(nullable = false)
    private LocalDate dateEcheance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ModePaiement modePaiement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutPaiement statut;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contrat_id", nullable = false)
    private Contrat contrat;

    public Paiement() {
        this.statut = StatutPaiement.EN_ATTENTE;
    }

    public Paiement(String identifiantTransaction, Double montant, LocalDate dateEcheance, 
                    ModePaiement modePaiement, Contrat contrat) {
        this();
        this.identifiantTransaction = identifiantTransaction;
        this.montant = montant;
        this.dateEcheance = dateEcheance;
        this.modePaiement = modePaiement;
        this.contrat = contrat;
    }

    // Méthode métier du diagramme
    public void validerPaiement() {
        this.statut = StatutPaiement.VALIDE;
        this.datePaiement = LocalDateTime.now();
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getIdentifiantTransaction() { return identifiantTransaction; }
    public void setIdentifiantTransaction(String identifiantTransaction) { this.identifiantTransaction = identifiantTransaction; }

    public Double getMontant() { return montant; }
    public void setMontant(Double montant) { this.montant = montant; }

    public LocalDateTime getDatePaiement() { return datePaiement; }
    public void setDatePaiement(LocalDateTime datePaiement) { this.datePaiement = datePaiement; }

    public LocalDate getDateEcheance() { return dateEcheance; }
    public void setDateEcheance(LocalDate dateEcheance) { this.dateEcheance = dateEcheance; }

    public ModePaiement getModePaiement() { return modePaiement; }
    public void setModePaiement(ModePaiement modePaiement) { this.modePaiement = modePaiement; }

    public StatutPaiement getStatut() { return statut; }
    public void setStatut(StatutPaiement statut) { this.statut = statut; }

    public Contrat getContrat() { return contrat; }
    public void setContrat(Contrat contrat) { this.contrat = contrat; }
}