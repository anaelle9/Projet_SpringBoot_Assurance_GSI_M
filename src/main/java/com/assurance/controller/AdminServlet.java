
package com.assurance.controller;

import java.io.IOException;
import java.util.List;

import com.assurance.dao.UtilisateurDAO;
import com.assurance.dao.ClientDAO;
import com.assurance.dao.AgentDAO;
import com.assurance.model.Utilisateur;
import com.assurance.model.Client;
import com.assurance.model.Agent;
import com.assurance.model.Role;
import com.assurance.util.HibernateUtil;

import org.hibernate.Session;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin/utilisateurs")
public class AdminServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private UtilisateurDAO utilisateurDAO;

    @Override
    public void init() {
        utilisateurDAO = new UtilisateurDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Verifier que l'utilisateur est administrateur
        HttpSession session = request.getSession(false);

        if (session == null ||
            !"ADMIN".equals(session.getAttribute("userRole"))) {

            response.sendError(403, "Acces reserve aux administrateurs");
            return;
        }

        // Recuperer l'utilisateur a modifier
        String action = request.getParameter("action");

        if ("modifier".equals(action)) {

            try {
                Long id = Long.parseLong(request.getParameter("id"));

                Utilisateur utilisateur = utilisateurDAO.findById(id);

                if (utilisateur == null) {
                    response.sendError(404, "Utilisateur introuvable");
                    return;
                }

                request.setAttribute("utilisateurAModifier", utilisateur);

            } catch (NumberFormatException e) {
                response.sendError(400, "Identifiant invalide");
                return;
            }
        }

        // Afficher tous les utilisateurs
        List<Utilisateur> utilisateurs = utilisateurDAO.findAll();

        request.setAttribute("utilisateurs", utilisateurs);

        request.getRequestDispatcher(
            "/WEB-INF/views/gestion-utilisateurs.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // Verifier que l'utilisateur est administrateur
        HttpSession session = request.getSession(false);

        if (session == null ||
            !"ADMIN".equals(session.getAttribute("userRole"))) {

            response.sendError(403, "Acces reserve aux administrateurs");
            return;
        }

        String action = request.getParameter("action");

        // AJOUTER UN CLIENT
        if ("ajouterClient".equals(action)) {

            String nom = request.getParameter("nom");
            String prenom = request.getParameter("prenom");
            String email = request.getParameter("email");
            String motDePasse = request.getParameter("motDePasse");
            String telephone = request.getParameter("telephone");
            String adresse = request.getParameter("adresse");
            String numeroSS = request.getParameter("numeroSecuriteSociale");

            if (nom == null || nom.isBlank() ||
                prenom == null || prenom.isBlank() ||
                email == null || email.isBlank() ||
                motDePasse == null || motDePasse.isBlank()) {

                response.sendError(400, "Champs obligatoires manquants");
                return;
            }

            if (utilisateurDAO.findByEmail(email.trim()) != null) {
                response.sendError(400, "Cet email existe deja");
                return;
            }

            Client client = new Client(
                nom.trim(), prenom.trim(), email.trim(),
                motDePasse, telephone, adresse, numeroSS
            );

            ClientDAO clientDAO = new ClientDAO();
            clientDAO.save(client);
        }

        // AJOUTER UN AGENT
        else if ("ajouterAgent".equals(action)) {

            String nom = request.getParameter("nom");
            String prenom = request.getParameter("prenom");
            String email = request.getParameter("email");
            String motDePasse = request.getParameter("motDePasse");
            String matricule = request.getParameter("matricule");

            if (nom == null || nom.isBlank() ||
                prenom == null || prenom.isBlank() ||
                email == null || email.isBlank() ||
                motDePasse == null || motDePasse.isBlank() ||
                matricule == null || matricule.isBlank()) {

                response.sendError(400, "Champs obligatoires manquants");
                return;
            }

            if (utilisateurDAO.findByEmail(email.trim()) != null) {
                response.sendError(400, "Email deja utilise");
                return;
            }

            Agent agent = new Agent(
                nom.trim(),
                prenom.trim(),
                email.trim(),
                motDePasse,
                matricule.trim()
            );

            AgentDAO agentDAO = new AgentDAO();
            agentDAO.save(agent);
        }

        // MODIFIER UN UTILISATEUR
        else if ("modifierUtilisateur".equals(action)) {

            try {
                Long id = Long.parseLong(request.getParameter("id"));

                Utilisateur utilisateur = utilisateurDAO.findById(id);

                if (utilisateur == null) {
                    response.sendError(404, "Utilisateur introuvable");
                    return;
                }

                String nom = request.getParameter("nom");
                String prenom = request.getParameter("prenom");
                String email = request.getParameter("email");

                if (nom == null || nom.isBlank() ||
                    prenom == null || prenom.isBlank() ||
                    email == null || email.isBlank()) {

                    response.sendError(400, "Champs obligatoires manquants");
                    return;
                }

                Utilisateur autre = utilisateurDAO.findByEmail(email.trim());

                if (autre != null && !autre.getId().equals(id)) {
                    response.sendError(400, "Email deja utilise");
                    return;
                }

                utilisateur.setNom(nom.trim());
                utilisateur.setPrenom(prenom.trim());
                utilisateur.setEmail(email.trim());

                utilisateurDAO.update(utilisateur);

            } catch (NumberFormatException e) {
                response.sendError(400, "Identifiant invalide");
                return;
            }
        }

        // SUPPRIMER UN UTILISATEUR
        else if ("supprimerUtilisateur".equals(action)) {

            try {
                Long id = Long.parseLong(request.getParameter("id"));

                Utilisateur utilisateur = utilisateurDAO.findById(id);

                if (utilisateur == null) {
                    response.sendError(404, "Utilisateur introuvable");
                    return;
                }

                // Ne jamais supprimer un administrateur
                if (utilisateur.getRole() == Role.ADMIN) {
                    response.sendError(403, "Suppression interdite");
                    return;
                }

                // Verifier les contrats d'un client
                if (utilisateur instanceof Client) {

                    try (Session hibernateSession =
                            HibernateUtil.getSessionFactory().openSession()) {

                        Long nombreContrats = hibernateSession.createQuery(
                            "select count(c) from Contrat c where c.client.id = :id",
                            Long.class
                        )
                        .setParameter("id", utilisateur.getId())
                        .getSingleResult();

                        if (nombreContrats > 0) {
                            response.sendError(400,
                                "Impossible de supprimer un client ayant des contrats");
                            return;
                        }
                    }
                }

                // Verifier les sinistres d'un agent
                if (utilisateur instanceof Agent) {

                    try (Session hibernateSession =
                            HibernateUtil.getSessionFactory().openSession()) {

                        Long nombreSinistres = hibernateSession.createQuery(
                            "select count(s) from Sinistre s "
                            + "where s.agentInstructeur.id = :id",
                            Long.class
                        )
                        .setParameter("id", utilisateur.getId())
                        .getSingleResult();

                        if (nombreSinistres > 0) {
                            response.sendError(400,
                                "Impossible de supprimer un agent qui gere des sinistres");
                            return;
                        }
                    }
                }

                utilisateurDAO.delete(utilisateur);

            } catch (NumberFormatException e) {
                response.sendError(400, "Identifiant invalide");
                return;
            }
        }

        // Revenir a la liste des utilisateurs
        response.sendRedirect(
            request.getContextPath() + "/admin/utilisateurs"
        );
    }
}
