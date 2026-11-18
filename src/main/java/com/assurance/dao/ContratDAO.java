package com.assurance.dao;

import com.assurance.model.Contrat;
import com.assurance.model.StatutContrat;
import org.hibernate.Session;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ContratDAO extends AbstractHibernateDAO<Contrat, Long> {

    public ContratDAO() {
        super(Contrat.class);
    }

    // Contrats d'un client (client + type chargés pour usage hors session)
    public List<Contrat> findByClientId(Long clientId) {
        try (Session session = getSession()) {
            return session.createQuery(
                    "select c from Contrat c "
                  + "join fetch c.client cl "
                  + "join fetch c.typeAssurance t "
                  + "where cl.id = :clientId order by c.dateDebut desc",
                    Contrat.class)
                .setParameter("clientId", clientId)
                .getResultList();
        }
    }

    // Contrats actifs à la date du jour
    public List<Contrat> findContratsActifs() {
        LocalDate today = LocalDate.now();
        try (Session session = getSession()) {
            return session.createQuery(
                    "select c from Contrat c "
                  + "join fetch c.client "
                  + "join fetch c.typeAssurance "
                  + "where c.statut = :statut "
                  + "and c.dateDebut <= :today and c.dateFin >= :today",
                    Contrat.class)
                .setParameter("statut", StatutContrat.ACTIF)
                .setParameter("today", today)
                .getResultList();
        }
    }

    // Contrats actifs d'un client donné
    public List<Contrat> findContratsActifsByClientId(Long clientId) {
        LocalDate today = LocalDate.now();
        try (Session session = getSession()) {
            return session.createQuery(
                    "select c from Contrat c "
                  + "join fetch c.typeAssurance "
                  + "where c.client.id = :clientId and c.statut = :statut "
                  + "and c.dateDebut <= :today and c.dateFin >= :today",
                    Contrat.class)
                .setParameter("clientId", clientId)
                .setParameter("statut", StatutContrat.ACTIF)
                .setParameter("today", today)
                .getResultList();
        }
    }

    public List<Contrat> findByStatut(StatutContrat statut) {
        try (Session session = getSession()) {
            return session.createQuery(
                    "from Contrat c where c.statut = :statut", Contrat.class)
                .setParameter("statut", statut)
                .getResultList();
        }
    }

    public List<Contrat> findByTypeAssuranceId(Long typeId) {
        try (Session session = getSession()) {
            return session.createQuery(
                    "from Contrat c where c.typeAssurance.id = :typeId", Contrat.class)
                .setParameter("typeId", typeId)
                .getResultList();
        }
    }

    // Contrats actifs arrivant à échéance dans les N prochains jours
    public List<Contrat> findContratsExpirantAvant(int jours) {
        LocalDate today = LocalDate.now();
        try (Session session = getSession()) {
            return session.createQuery(
                    "select c from Contrat c join fetch c.client "
                  + "where c.statut = :statut and c.dateFin between :today and :limite "
                  + "order by c.dateFin",
                    Contrat.class)
                .setParameter("statut", StatutContrat.ACTIF)
                .setParameter("today", today)
                .setParameter("limite", today.plusDays(jours))
                .getResultList();
        }
    }

    public Optional<Contrat> findByNumero(String numeroContrat) {
        try (Session session = getSession()) {
            return session.createQuery(
                    "from Contrat c where c.numeroContrat = :num", Contrat.class)
                .setParameter("num", numeroContrat)
                .uniqueResultOptional();
        }
    }

    // Contrat avec client, type et garanties chargés
    public Contrat findByIdWithDetails(Long id) {
        try (Session session = getSession()) {
            return session.createQuery(
                    "select distinct c from Contrat c "
                  + "join fetch c.client "
                  + "join fetch c.typeAssurance "
                  + "left join fetch c.garanties "
                  + "where c.id = :id",
                    Contrat.class)
                .setParameter("id", id)
                .uniqueResult();
        }
    }
}
