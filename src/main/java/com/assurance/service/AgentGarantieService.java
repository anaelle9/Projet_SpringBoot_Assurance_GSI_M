package com.assurance.service;

import com.assurance.model.Garantie;
import com.assurance.model.TypeAssurance;
import com.assurance.repository.GarantieRepository;
import com.assurance.repository.TypeAssuranceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Espace agent : gestion des garanties.
 * La création et la modification réutilisent AdminAssuranceService (mêmes règles de validation) ;
 * ce service ajoute la consultation de l'utilisation et la suppression.
 */
@Service
public class AgentGarantieService {

    private final GarantieRepository garantieRepository;
    private final TypeAssuranceRepository typeAssuranceRepository;
    private final AdminAssuranceService adminAssuranceService;

    public AgentGarantieService(GarantieRepository garantieRepository,
                                TypeAssuranceRepository typeAssuranceRepository,
                                AdminAssuranceService adminAssuranceService) {
        this.garantieRepository = garantieRepository;
        this.typeAssuranceRepository = typeAssuranceRepository;
        this.adminAssuranceService = adminAssuranceService;
    }

    public record LigneGarantie(Garantie garantie, long nbContrats, List<String> formules) {}

    @Transactional(readOnly = true)
    public List<LigneGarantie> lister() {
        return garantieRepository.findAllByOrderByNomAsc().stream()
                .map(g -> new LigneGarantie(g,
                        garantieRepository.compterContratsUtilisant(g.getId()),
                        garantieRepository.typesProposant(g.getId()).stream().map(TypeAssurance::getNom).toList()))
                .toList();
    }

    @Transactional
    public void creer(String nom, String description, Double plafond) {
        adminAssuranceService.creerGarantie(nom, description, plafond);
    }

    @Transactional
    public void modifier(Long id, String nom, String description, Double plafond) {
        adminAssuranceService.modifierGarantie(id, nom, description, plafond);
    }

    /**
     * Suppression autorisée seulement si aucun contrat ne l'utilise
     * (sinon on perdrait la couverture d'un assuré). Elle est retirée des formules qui la proposent.
     */
    @Transactional
    public String supprimer(Long id) {
        Garantie garantie = garantieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Garantie introuvable."));
        long nbContrats = garantieRepository.compterContratsUtilisant(id);
        if (nbContrats > 0) {
            throw new IllegalStateException("La garantie « " + garantie.getNom() + " » est utilisée par "
                    + nbContrats + " contrat(s) : retirez-la de ces contrats avant de la supprimer.");
        }
        for (TypeAssurance type : garantieRepository.typesProposant(id)) {
            type.getGaranties().removeIf(g -> g.getId().equals(id));
            typeAssuranceRepository.save(type);
        }
        garantieRepository.delete(garantie);
        return garantie.getNom();
    }
}
