package com.assurance.dao;

import org.hibernate.Session;
import org.hibernate.query.Query;
import com.assurance.model.Utilisateur;
import com.assurance.util.HibernateUtil;

public class UtilisateurDAO extends AbstractHibernateDAO<Utilisateur, Long> {
	
	public UtilisateurDAO() {
		super(Utilisateur.class);
	}
	
	public Utilisateur findByEmail(String email) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Utilisateur u WHERE u.email = :email";
            Query<Utilisateur> query = session.createQuery(hql, Utilisateur.class);
            query.setParameter("email", email);
            return query.uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public Utilisateur authentifier(String email, String motDePasse) {
        Utilisateur user = findByEmail(email);
        if (user != null && user.getMotDePasse() != null && user.getMotDePasse().equals(motDePasse)) {
            return user;
        }
        return null;
    }

}
