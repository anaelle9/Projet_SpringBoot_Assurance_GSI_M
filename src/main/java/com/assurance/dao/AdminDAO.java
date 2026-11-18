package com.assurance.dao;

import com.assurance.model.Administrateur;

public class AdminDAO extends AbstractHibernateDAO<Administrateur, Long> {

    public AdminDAO() {
        super(Administrateur.class);
    }
}