package com.assurance.dao;

import org.hibernate.Session;
import org.hibernate.query.Query;
import com.assurance.model.Agent;
import com.assurance.util.HibernateUtil;

public class AgentDAO extends AbstractHibernateDAO<Agent, Long> {

    public AgentDAO() {
        super(Agent.class);
    }

    public Agent findByMatricule(String matricule) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Agent a WHERE a.matricule = :matricule";
            Query<Agent> query = session.createQuery(hql, Agent.class);
            query.setParameter("matricule", matricule);
            return query.uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}