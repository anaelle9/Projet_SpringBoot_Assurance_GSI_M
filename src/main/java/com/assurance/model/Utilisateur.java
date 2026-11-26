
package com.assurance.model;

import java.io.Serializable;
import java.time.LocalDate;
import jakarta.persistence.*;

@Entity
@Table(name = "utilisateurs")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Utilisateur implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    @Column(nullable = false, length = 50)
    protected String nom;

    @Column(nullable = false, length = 50)
    protected String prenom;

    @Column(nullable = false, unique = true, length = 100)
    protected String email;

    @Column(nullable = false)
    protected String motDePasse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    protected Role role;

    @Column(nullable = false)
    protected LocalDate dateCreation;

    // NOUVEAU : indique si le compte est actif ou désactivé.
    // Par défaut, un nouvel utilisateur possède un compte actif.
    // Le DEFAULT TRUE protège également les comptes déjà présents
    // lors de l'ajout de la colonne dans MySQL.
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    protected boolean actif = true;


    // CONSTRUCTEURS

    public Utilisateur() {
        this.dateCreation = LocalDate.now();
    }

    public Utilisateur(String nom, String prenom,
                       String email, String motDePasse, Role role) {
        this();
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.role = role;
    }


    // METHODES EXISTANTES

    public Boolean seConnecter() {
        return isActif();
    }

    public void seDeconnecter() {}

    public void modifierProfil() {}


    // GETTERS ET SETTERS

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }


    // NOUVEAU : GESTION DE L'ACTIVATION DU COMPTE

    // Retourne true si le compte est actif.
    public boolean isActif() {
        return actif;
    }

    // Permet à l'administrateur d'activer ou de désactiver un compte.
    public void setActif(boolean actif) {
        this.actif = actif;
    }
}
