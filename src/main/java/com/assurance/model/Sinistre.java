package com.assurance.model;

import java.io.Serializable;
import java.time.LocalDate;
import jakarta.persistence.*;

@Entity
@Table(name = "sinistres")
public class Sinistre implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String numeroSinistre;

    @Column(nullable = false)
    private LocalDate dateDeclaration;

    @Column(nullable = false)
    private LocalDate dateSurvenance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeSinistre typeSinistre;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Double montantEstime;
    private Double montantIndemnisation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutSinistre statut;

    private String piecesJustificatives;

    @Column(columnDefinition = "TEXT")
    private String commentaireAgent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contrat_id", nullable = false)
    private Contrat contrat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private Agent agentInstructeur;

    public Sinistre() {
        this.dateDeclaration = LocalDate.now();
        this.statut = StatutSinistre.DECLARE;
    }

    public Sinistre(String numeroSinistre, LocalDate dateSurvenance, TypeSinistre typeSinistre, 
                    String description, Double montantEstime, Contrat contrat) {
        this();
        this.numeroSinistre = numeroSinistre;
        this.dateSurvenance = dateSurvenance;
        this.typeSinistre = typeSinistre;
        this.description = description;
        this.montantEstime = montantEstime;
        this.contrat = contrat;
    }

    // Méthode métier du diagramme
    public void mettreAJourStatut(StatutSinistre statut) {
        this.statut = statut;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumeroSinistre() { return numeroSinistre; }
    public void setNumeroSinistre(String numeroSinistre) { this.numeroSinistre = numeroSinistre; }

    public LocalDate getDateDeclaration() { return dateDeclaration; }
    public void setDateDeclaration(LocalDate dateDeclaration) { this.dateDeclaration = dateDeclaration; }

    public LocalDate getDateSurvenance() { return dateSurvenance; }
    public void setDateSurvenance(LocalDate dateSurvenance) { this.dateSurvenance = dateSurvenance; }

    public TypeSinistre getTypeSinistre() { return typeSinistre; }
    public void setTypeSinistre(TypeSinistre typeSinistre) { this.typeSinistre = typeSinistre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getMontantEstime() { return montantEstime; }
    public void setMontantEstime(Double montantEstime) { this.montantEstime = montantEstime; }

    public Double getMontantIndemnisation() { return montantIndemnisation; }
    public void setMontantIndemnisation(Double montantIndemnisation) { this.montantIndemnisation = montantIndemnisation; }

    public StatutSinistre getStatut() { return statut; }
    public void setStatut(StatutSinistre statut) { this.statut = statut; }

    public String getPiecesJustificatives() { return piecesJustificatives; }
    public void setPiecesJustificatives(String piecesJustificatives) { this.piecesJustificatives = piecesJustificatives; }

    public String getCommentaireAgent() { return commentaireAgent; }
    public void setCommentaireAgent(String commentaireAgent) { this.commentaireAgent = commentaireAgent; }

    public Contrat getContrat() { return contrat; }
    public void setContrat(Contrat contrat) { this.contrat = contrat; }

    public Agent getAgentInstructeur() { return agentInstructeur; }
    public void setAgentInstructeur(Agent agentInstructeur) { this.agentInstructeur = agentInstructeur; }
}