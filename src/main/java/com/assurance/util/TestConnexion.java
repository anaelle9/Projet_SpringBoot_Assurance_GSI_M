package com.assurance.util;

import org.hibernate.Session;

public class TestConnexion {
    public static void main(String[] args) {
        System.out.println(">>> Démarrage du test Hibernate...");
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            System.out.println(">>> Succès : Session Hibernate ouverte et tables synchronisées dans MySQL !");
        } catch (Exception e) {
            System.err.println(">>> Erreur de connexion : " + e.getMessage());
            e.printStackTrace();
        } finally {
            HibernateUtil.shutdown();
        }
    }
}