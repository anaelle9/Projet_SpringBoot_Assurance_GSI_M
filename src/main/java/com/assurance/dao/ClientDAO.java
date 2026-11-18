package com.assurance.dao;

import com.assurance.model.Client;
import org.hibernate.Session;
import java.util.Optional;

public class ClientDAO extends AbstractHibernateDAO<Client, Long> {

    public ClientDAO() {
        super(Client.class);
    }

    // Méthode spécifique utile pour vérifier les doublons ou la connexion
    public Optional<Client> findByEmail(String email) {
        try (Session session = getSession()) {
            return session.createQuery("from Client where email = :email", Client.class)
                    .setParameter("email", email)
                    .uniqueResultOptional();
        }
    }
}