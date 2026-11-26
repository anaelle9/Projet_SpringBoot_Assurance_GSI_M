
package com.assurance.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.assurance.model.TypeAssurance;
import com.assurance.model.Garantie;
import com.assurance.repository.TypeAssuranceRepository;
import com.assurance.repository.GarantieRepository;

/**
 * Service d'administration des assurances et des garanties.
 *
 * Il permet de :
 * - créer et modifier des types d'assurance ;
 * - créer et modifier des garanties et leurs plafonds ;
 * - associer ou retirer une garantie d'une assurance.
 */
@Service
public class AdminAssuranceService {

    private final TypeAssuranceRepository assuranceRepository;
    private final GarantieRepository garantieRepository;

    // Injection des repositories par Spring.
    public AdminAssuranceService(
            TypeAssuranceRepository assuranceRepository,
            GarantieRepository garantieRepository) {

        this.assuranceRepository = assuranceRepository;
        this.garantieRepository = garantieRepository;
    }

    // ==================================================
    // 1. CONSULTER LES ASSURANCES ET LES GARANTIES
    // ==================================================

    @Transactional(readOnly = true)
    public List<TypeAssurance> listerAssurances() {

        // Récupère les assurances par ordre alphabétique.
        List<TypeAssurance> assurances =
                assuranceRepository.findAll(Sort.by("nom"));

        // Charge les garanties dans la transaction.
        // Cela évite les erreurs de chargement LAZY
        // lorsque Thymeleaf affichera la liste.
        for (TypeAssurance assurance : assurances) {
            assurance.getGaranties().size();
        }

        return assurances;
    }

    @Transactional(readOnly = true)
    public List<Garantie> listerGaranties() {
        return garantieRepository.findAll(Sort.by("nom"));
    }

    @Transactional(readOnly = true)
    public Optional<TypeAssurance> trouverAssurance(Long id) {
        return assuranceRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Garantie> trouverGarantie(Long id) {
        return garantieRepository.findById(id);
    }

    // ==================================================
    // 2. CRÉER UN TYPE D'ASSURANCE
    // ==================================================

    @Transactional
    public void creerAssurance(
            String nom,
            String description,
            Double prixDeBase) {

        verifierNom(nom);
        verifierMontant(prixDeBase, "Le prix de base", false);

        // Création de l'entité avec son constructeur existant.
        TypeAssurance assurance = new TypeAssurance(
                nom.trim(),
                nettoyer(description),
                prixDeBase
        );

        // Enregistrement dans MySQL.
        assuranceRepository.save(assurance);
    }

    // ==================================================
    // 3. MODIFIER UN TYPE D'ASSURANCE
    // ==================================================

    @Transactional
    public void modifierAssurance(
            Long id,
            String nom,
            String description,
            Double prixDeBase) {

        // Vérification de l'existence de l'assurance.
        TypeAssurance assurance = assuranceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Type d'assurance introuvable."));

        verifierNom(nom);
        verifierMontant(prixDeBase, "Le prix de base", false);

        // Modification des informations existantes.
        assurance.setNom(nom.trim());
        assurance.setDescription(nettoyer(description));
        assurance.setPrixDeBase(prixDeBase);

        assuranceRepository.save(assurance);
    }

    // ==================================================
    // 4. CRÉER UNE GARANTIE
    // ==================================================

    @Transactional
    public void creerGarantie(
            String nom,
            String description,
            Double montantPlafond) {

        verifierNom(nom);
        verifierMontant(montantPlafond, "Le plafond", true);

        Garantie garantie = new Garantie(
                nom.trim(),
                nettoyer(description),
                montantPlafond
        );

        garantieRepository.save(garantie);
    }

    // ==================================================
    // 5. MODIFIER UNE GARANTIE ET SON PLAFOND
    // ==================================================

    @Transactional
    public void modifierGarantie(
            Long id,
            String nom,
            String description,
            Double montantPlafond) {

        Garantie garantie = garantieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Garantie introuvable."));

        verifierNom(nom);
        verifierMontant(montantPlafond, "Le plafond", true);

        garantie.setNom(nom.trim());
        garantie.setDescription(nettoyer(description));
        garantie.setMontantPlafond(montantPlafond);

        garantieRepository.save(garantie);
    }

    // ==================================================
    // 6. ASSOCIER UNE GARANTIE À UNE ASSURANCE
    // ==================================================

    @Transactional
    public void ajouterGarantie(
            Long assuranceId,
            Long garantieId) {

        TypeAssurance assurance = assuranceRepository
                .findById(assuranceId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Type d'assurance introuvable."));

        Garantie garantie = garantieRepository
                .findById(garantieId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Garantie introuvable."));

        // Empêche une association en double.
        boolean dejaPresente = assurance.getGaranties()
                .stream()
                .anyMatch(g -> g.getId().equals(garantieId));

        if (dejaPresente) {
            throw new IllegalArgumentException(
                    "Cette garantie est déjà associée à cette assurance.");
        }

        // Réutilise la méthode métier de TypeAssurance.java.
        assurance.ajouterGarantie(garantie);

        // JPA enregistre l'association dans
        // la table type_assurance_garanties.
        assuranceRepository.save(assurance);
    }

    // ==================================================
    // 7. RETIRER UNE GARANTIE D'UNE ASSURANCE
    // ==================================================

    @Transactional
    public void retirerGarantie(
            Long assuranceId,
            Long garantieId) {

        TypeAssurance assurance = assuranceRepository
                .findById(assuranceId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Type d'assurance introuvable."));

        // Recherche la garantie parmi celles déjà associées.
        Garantie garantieAssociee = assurance.getGaranties()
                .stream()
                .filter(g -> g.getId().equals(garantieId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cette garantie n'est pas associée à cette assurance."));

        // Retire uniquement l'association.
        // La garantie existe toujours dans la base.
        assurance.retirerGarantie(garantieAssociee);

        assuranceRepository.save(assurance);
    }

    // ==================================================
    // 8. MÉTHODES DE VALIDATION
    // ==================================================

    private void verifierNom(String nom) {

        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom est obligatoire.");
        }

        if (nom.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Le nom ne doit pas dépasser 100 caractères.");
        }
    }

    private void verifierMontant(
            Double montant,
            String libelle,
            boolean strictementPositif) {

        // Refuse les valeurs nulles, infinies ou non numériques.
        if (montant == null || !Double.isFinite(montant)) {
            throw new IllegalArgumentException(
                    libelle + " doit être un montant valide.");
        }

        if (strictementPositif && montant <= 0) {
            throw new IllegalArgumentException(
                    libelle + " doit être supérieur à zéro.");
        }

        if (!strictementPositif && montant < 0) {
            throw new IllegalArgumentException(
                    libelle + " ne peut pas être négatif.");
        }
    }

    private String nettoyer(String texte) {
        return texte == null ? "" : texte.trim();
    }
}
