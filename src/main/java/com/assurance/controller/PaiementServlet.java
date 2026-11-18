package com.assurance.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.assurance.dao.ContratDAO;
import com.assurance.dao.PaiementDAO;
import com.assurance.model.Contrat;
import com.assurance.model.ModePaiement;
import com.assurance.model.Paiement;
import com.assurance.model.Utilisateur;

/**
 * Suivi des paiements du client connecté, contrat par contrat, et création d'un paiement.
 * Protégée par AuthFilter (/client/*) : seul un client y accède.
 */
@WebServlet("/client/paiements")
public class PaiementServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ContratDAO contratDAO = new ContratDAO();
    private final PaiementDAO paiementDAO = new PaiementDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Utilisateur client = (Utilisateur) session.getAttribute("currentUser");

        // Les contrats du client connecté
        List<Contrat> contrats = contratDAO.findByClientId(client.getId());

        // Pour chaque contrat, la liste de ses paiements (clé = id du contrat)
        Map<Long, List<Paiement>> paiementsParContrat = new HashMap<>();
        for (Contrat c : contrats) {
            paiementsParContrat.put(c.getId(), paiementDAO.findByContratId(c.getId()));
        }

        request.setAttribute("contrats", contrats);
        request.setAttribute("paiementsParContrat", paiementsParContrat);

        // Message affiché après un paiement (lu puis effacé)
        request.setAttribute("flashMessage", session.getAttribute("flashMessage"));
        session.removeAttribute("flashMessage");

        request.getRequestDispatcher("/WEB-INF/views/client/paiements.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Utilisateur client = (Utilisateur) session.getAttribute("currentUser");

        String message;
        try {
            Long contratId = Long.valueOf(request.getParameter("contratId"));
            double montant = Double.parseDouble(request.getParameter("montant"));
            ModePaiement mode = ModePaiement.valueOf(request.getParameter("mode"));

            // Le contrat doit appartenir au client connecté
            Contrat contrat = null;
            for (Contrat c : contratDAO.findByClientId(client.getId())) {
                if (c.getId().equals(contratId)) {
                    contrat = c;
                    break;
                }
            }

            if (contrat == null) {
                message = "Contrat introuvable.";
            } else if (montant <= 0) {
                message = "Le montant doit être positif.";
            } else {
                // Création du paiement, puis validation immédiate (paiement simulé)
                Paiement paiement = new Paiement("PAY-" + System.currentTimeMillis(),
                        montant, LocalDate.now(), mode, contrat);
                paiement = paiementDAO.save(paiement);
                paiement.validerPaiement();
                paiementDAO.update(paiement);
                message = "Paiement " + paiement.getIdentifiantTransaction()
                        + " de " + montant + " € enregistré.";
            }
        } catch (IllegalArgumentException | NullPointerException e) {
            message = "Données de paiement invalides.";
        }

        session.setAttribute("flashMessage", message);
        response.sendRedirect(request.getContextPath() + "/client/paiements");
    }
}
