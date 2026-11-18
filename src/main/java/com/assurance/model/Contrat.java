package com.assurance.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

@Entity
@Table(name = "contrats")
public class Contrat implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String numeroContrat;

    @Column(nullable = false)
    private LocalDate dateDebut;

    @Column(nullable = false)
    private LocalDate dateFin;

    @Column(nullable = false)
    private Double prime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutContrat statut;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_assurance_id", nullable = false)
    private TypeAssurance typeAssurance;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "contrat_garanties",
        joinColumns = @JoinColumn(name = "contrat_id"),
        inverseJoinColumns = @JoinColumn(name = "garantie_id")
    )
    private List<Garantie> garanties = new ArrayList<>();

    @OneToMany(mappedBy = "contrat", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Sinistre> sinistres = new ArrayList<>();

    @OneToMany(mappedBy = "contrat", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Paiement> paiements = new ArrayList<>();

    public Contrat() {
        this.statut = StatutContrat.EN_ATTENTE;
    }

    public Contrat(String numeroContrat, LocalDate dateDebut, LocalDate dateFin, 
                   Double prime, Client client, TypeAssurance typeAssurance) {
        this();
        this.numeroContrat = numeroContrat;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.prime = prime;
        this.client = client;
        this.typeAssurance = typeAssurance;
    }

    // Méthodes métier du diagramme
    public void activer() {
        this.statut = StatutContrat.ACTIF;
    }

    public void suspendre() {
        this.statut = StatutContrat.SUSPENDU;
    }

    public void resilier() {
        this.statut = StatutContrat.RESILIE;
    }

    public void renouveler(LocalDate nouvelleDateFin) {
        this.dateFin = nouvelleDateFin;
        this.statut = StatutContrat.ACTIF;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumeroContrat() { return numeroContrat; }
    public void setNumeroContrat(String numeroContrat) { this.numeroContrat = numeroContrat; }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }

    public Double getPrime() { return prime; }
    public void setPrime(Double prime) { this.prime = prime; }

    public StatutContrat getStatut() { return statut; }
    public void setStatut(StatutContrat statut) { this.statut = statut; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public TypeAssurance getTypeAssurance() { return typeAssurance; }
    public void setTypeAssurance(TypeAssurance typeAssurance) { this.typeAssurance = typeAssurance; }

    public List<Garantie> getGaranties() { return garanties; }
    public void setGaranties(List<Garantie> garanties) { this.garanties = garanties; }

    public List<Sinistre> getSinistres() { return sinistres; }
    public void setSinistres(List<Sinistre> sinistres) { this.sinistres = sinistres; }

    public List<Paiement> getPaiements() { return paiements; }
    public void setPaiements(List<Paiement> paiements) { this.paiements = paiements; }
}