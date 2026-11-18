package com.assurance.controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.assurance.dao.PaiementDAO;
import com.assurance.model.Paiement;
import com.assurance.model.StatutPaiement;
import com.assurance.model.Utilisateur;

/**
 * Quittance d'un paiement validé. Le client ne peut voir que ses propres paiements.
 * Protégée par AuthFilter (/client/*).
 */
@WebServlet("/client/quittance")
public class QuittanceServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final PaiementDAO paiementDAO = new PaiementDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Utilisateur client = (Utilisateur) session.getAttribute("currentUser");

        Long id;
        try {
            id = Long.valueOf(request.getParameter("id"));
        } catch (NumberFormatException | NullPointerException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Paiement invalide.");
            return;
        }

        Paiement paiement = paiementDAO.findByIdAvecContrat(id);

        // Paiement inexistant, appartenant à un autre client, ou pas encore validé
        if (paiement == null
                || !paiement.getContrat().getClient().getId().equals(client.getId())) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Paiement introuvable.");
            return;
        }
        if (paiement.getStatut() != StatutPaiement.VALIDE) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Une quittance n'est disponible que pour un paiement validé.");
            return;
        }

        request.setAttribute("paiement", paiement);
        request.getRequestDispatcher("/WEB-INF/views/client/quittance.jsp")
               .forward(request, response);
    }
}
