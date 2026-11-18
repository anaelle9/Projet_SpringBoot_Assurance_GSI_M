package com.assurance.model;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

@Entity
@Table(name = "clients")
@PrimaryKeyJoinColumn(name = "utilisateur_id")
public class Client extends Utilisateur {
    private static final long serialVersionUID = 1L;

    @Column(length = 20)
    private String telephone;

    @Column(length = 255)
    private String adresse;

    @Column(name = "numero_securite_sociale", length = 30)
    private String numeroSecuriteSociale;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Contrat> contrats = new ArrayList<>();

    public Client() {
        super();
        this.role = Role.CLIENT;
    }

    public Client(String nom, String prenom, String email, String motDePasse, 
                  String telephone, String adresse, String numeroSecuriteSociale) {
        super(nom, prenom, email, motDePasse, Role.CLIENT);
        this.telephone = telephone;
        this.adresse = adresse;
        this.numeroSecuriteSociale = numeroSecuriteSociale;
    }

    public List<Contrat> consulterContrats() {
        return this.contrats;
    }

    public Sinistre declarerSinistre() {
        return new Sinistre();
    }

    public List<Paiement> consulterPaiements() {
        List<Paiement> list = new ArrayList<>();
        for (Contrat c : contrats) {
            list.addAll(c.getPaiements());
        }
        return list;
    }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getNumeroSecuriteSociale() { return numeroSecuriteSociale; }
    public void setNumeroSecuriteSociale(String numeroSecuriteSociale) { this.numeroSecuriteSociale = numeroSecuriteSociale; }

    public List<Contrat> getContrats() { return contrats; }
    public void setContrats(List<Contrat> contrats) { this.contrats = contrats; }
}