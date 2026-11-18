package com.assurance.dao;

import com.assurance.model.TypeAssurance;
import org.hibernate.Session;

import java.util.List;
import java.util.Optional;

public class TypeAssuranceDAO extends AbstractHibernateDAO<TypeAssurance, Long> {

    public TypeAssuranceDAO() {
        super(TypeAssurance.class);
    }

    public Optional<TypeAssurance> findByNom(String nom) {
        try (Session session = getSession()) {
            return session.createQuery(
                    "from TypeAssurance t where t.nom = :nom", TypeAssurance.class)
                .setParameter("nom", nom)
                .uniqueResultOptional();
        }
    }

    public List<TypeAssurance> findByPrixMax(Double prixMax) {
        try (Session session = getSession()) {
            return session.createQuery(
                    "from TypeAssurance t where t.prixDeBase <= :prix order by t.prixDeBase",
                    TypeAssurance.class)
                .setParameter("prix", prixMax)
                .getResultList();
        }
    }

    // Type d'assurance avec ses garanties chargées
    public TypeAssurance findByIdWithGaranties(Long id) {
        try (Session session = getSession()) {
            return session.createQuery(
                    "select distinct t from TypeAssurance t "
                  + "left join fetch t.garanties where t.id = :id",
                    TypeAssurance.class)
                .setParameter("id", id)
                .uniqueResult();
        }
    }

    // Catalogue complet (types + garanties)
    public List<TypeAssurance> findAllWithGaranties() {
        try (Session session = getSession()) {
            return session.createQuery(
                    "select distinct t from TypeAssurance t "
                  + "left join fetch t.garanties order by t.nom",
                    TypeAssurance.class)
                .getResultList();
        }
    }
}
