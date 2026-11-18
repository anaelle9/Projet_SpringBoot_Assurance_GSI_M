package com.assurance.controller;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.assurance.dao.PaiementDAO;
import com.assurance.model.Paiement;
import com.assurance.model.StatutPaiement;

/**
 * Gestion des remboursements par l'agent : liste des paiements validés,
 * et passage au statut REMBOURSE.
 * Protégée par AuthFilter (/agent/*) : accessible aux agents et aux admins.
 */
@WebServlet("/agent/remboursements")
public class RemboursementServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final PaiementDAO paiementDAO = new PaiementDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Paiement> payes = paiementDAO.findByStatutAvecContrat(StatutPaiement.VALIDE);
        request.setAttribute("paiements", payes);

        // Message affiché après une action (lu puis effacé)
        HttpSession session = request.getSession(false);
        if (session != null) {
            request.setAttribute("flashMessage", session.getAttribute("flashMessage"));
            session.removeAttribute("flashMessage");
        }

        request.getRequestDispatcher("/WEB-INF/views/agent/remboursements.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String message;
        try {
            Long id = Long.valueOf(request.getParameter("id"));
            Paiement paiement = paiementDAO.findByIdAvecContrat(id);

            if (paiement == null) {
                message = "Paiement introuvable.";
            } else if (paiement.getStatut() != StatutPaiement.VALIDE) {
                message = "Remboursement impossible : le paiement n'est pas validé.";
            } else {
                paiement.setStatut(StatutPaiement.REMBOURSE);
                paiementDAO.update(paiement);
                message = "Paiement " + paiement.getIdentifiantTransaction() + " remboursé.";
            }
        } catch (NumberFormatException | NullPointerException e) {
            message = "Paiement invalide.";
        }

        request.getSession(true).setAttribute("flashMessage", message);
        response.sendRedirect(request.getContextPath() + "/agent/remboursements");
    }
}
