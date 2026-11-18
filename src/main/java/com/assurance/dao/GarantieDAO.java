package com.assurance.dao;

import com.assurance.model.Garantie;
import org.hibernate.Session;

import java.util.List;
import java.util.Optional;

public class GarantieDAO extends AbstractHibernateDAO<Garantie, Long> {

    public GarantieDAO() {
        super(Garantie.class);
    }

    // Garanties proposées par un type d'assurance
    public List<Garantie> findGarantiesByType(Long typeAssuranceId) {
        try (Session session = getSession()) {
            return session.createQuery(
                    "select g from TypeAssurance t join t.garanties g "
                  + "where t.id = :typeId order by g.nom",
                    Garantie.class)
                .setParameter("typeId", typeAssuranceId)
                .getResultList();
        }
    }

    // Garanties souscrites dans un contrat
    public List<Garantie> findByContratId(Long contratId) {
        try (Session session = getSession()) {
            return session.createQuery(
                    "select g from Contrat c join c.garanties g where c.id = :contratId",
                    Garantie.class)
                .setParameter("contratId", contratId)
                .getResultList();
        }
    }

    public Optional<Garantie> findByNom(String nom) {
        try (Session session = getSession()) {
            return session.createQuery(
                    "from Garantie g where g.nom = :nom", Garantie.class)
                .setParameter("nom", nom)
                .setMaxResults(1)
                .uniqueResultOptional();
        }
    }

    public List<Garantie> findByPlafondMin(Double montantMin) {
        try (Session session = getSession()) {
            return session.createQuery(
                    "from Garantie g where g.montantPlafond >= :min order by g.montantPlafond desc",
                    Garantie.class)
                .setParameter("min", montantMin)
                .getResultList();
        }
    }
}
