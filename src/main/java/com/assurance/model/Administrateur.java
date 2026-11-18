package com.assurance.model;

import jakarta.persistence.*;

@Entity
@Table(name = "administrateurs")
@PrimaryKeyJoinColumn(name = "utilisateur_id")
public class Administrateur extends Utilisateur {
    private static final long serialVersionUID = 1L;

    public Administrateur() {
        super();
        this.role = Role.ADMIN;
    }

    public Administrateur(String nom, String prenom, String email, String motDePasse) {
        super(nom, prenom, email, motDePasse, Role.ADMIN);
    }

    public void gererUtilisateurs() {}
    public void gererTypesAssurance() {}
    public void consulterStatistiquesGlobales() {}
}