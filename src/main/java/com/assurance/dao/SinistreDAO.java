
package com.assurance.dao;

import com.assurance.model.Sinistre;
import com.assurance.model.StatutSinistre;
import org.hibernate.Session;
import java.util.List;

public class SinistreDAO
        extends AbstractHibernateDAO<Sinistre, Long> {

    public SinistreDAO() {
        super(Sinistre.class);
    }

    // Rechercher les sinistres par statut
    public List<Sinistre> findByStatut(StatutSinistre statut) {
        try (Session session = getSession()) {
            return session.createQuery(
                "from Sinistre s where s.statut = :statut",
                Sinistre.class
            )
            .setParameter("statut", statut)
            .getResultList();
        }
    }

    // Rechercher les sinistres d'un contrat
    public List<Sinistre> findByContratId(Long contratId) {
        try (Session session = getSession()) {
            return session.createQuery(
                "from Sinistre s where s.contrat.id = :id",
                Sinistre.class
            )
            .setParameter("id", contratId)
            .getResultList();
        }
    }

    // Requête commune : sinistre + contrat + client + type d'assurance + agent (évite les LazyInitializationException dans la JSP)
    private static final String SELECT_AVEC_DETAILS =
            "select s from Sinistre s join fetch s.contrat c "
          + "join fetch c.client join fetch c.typeAssurance "
          + "left join fetch s.agentInstructeur ";

    // Tous les sinistres (ou ceux d'un statut si statut != null), les plus récents d'abord
    public List<Sinistre> findAllAvecDetails(StatutSinistre statut) {
        try (Session session = getSession()) {
            String hql = SELECT_AVEC_DETAILS
                    + (statut != null ? "where s.statut = :statut " : "")
                    + "order by s.dateDeclaration desc, s.id desc";
            var query = session.createQuery(hql, Sinistre.class);
            if (statut != null) {
                query.setParameter("statut", statut);
            }
            return query.getResultList();
        }
    }

    // Un sinistre avec toutes ses relations chargées (pour la fiche de traitement)
    public Sinistre findByIdAvecDetails(Long id) {
        try (Session session = getSession()) {
            return session.createQuery(SELECT_AVEC_DETAILS + "where s.id = :id", Sinistre.class)
                    .setParameter("id", id)
                    .uniqueResult();
        }
    }
}
