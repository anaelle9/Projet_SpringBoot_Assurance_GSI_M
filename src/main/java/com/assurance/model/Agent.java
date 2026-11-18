package com.assurance.model;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

@Entity
@Table(name = "agents")
@PrimaryKeyJoinColumn(name = "utilisateur_id")
public class Agent extends Utilisateur {
    private static final long serialVersionUID = 1L;

    @Column(unique = true, length = 30)
    private String matricule;

    @OneToMany(mappedBy = "agentInstructeur", fetch = FetchType.LAZY)
    private List<Sinistre> sinistresInstruits = new ArrayList<>();

    public Agent() {
        super();
        this.role = Role.AGENT;
    }

    public Agent(String nom, String prenom, String email, String motDePasse, String matricule) {
        super(nom, prenom, email, motDePasse, Role.AGENT);
        this.matricule = matricule;
    }

    public void creerContrat(Contrat c) {}

    public void traiterSinistre(Sinistre s, StatutSinistre statut) {
        if (s != null) {
            s.mettreAJourStatut(statut);
        }
    }

    public void enregistrerPaiement(Paiement p) {}

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }

    public List<Sinistre> getSinistresInstruits() { return sinistresInstruits; }
    public void setSinistresInstruits(List<Sinistre> sinistresInstruits) { this.sinistresInstruits = sinistresInstruits; }
}