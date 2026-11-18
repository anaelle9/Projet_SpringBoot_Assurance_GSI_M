package com.assurance.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.assurance.dao.PaiementDAO;
import com.assurance.model.Paiement;
import com.assurance.model.StatutPaiement;

/**
 * Liste de tous les paiements, tous statuts confondus, pour l'agent.
 * Protégée par AuthFilter (/agent/*) : accessible aux agents et aux admins.
 */
@WebServlet("/agent/paiements")
public class AgentPaiementServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final PaiementDAO paiementDAO = new PaiementDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Paiement> tous = new ArrayList<>();
        for (StatutPaiement statut : StatutPaiement.values()) {
            tous.addAll(paiementDAO.findByStatutAvecContrat(statut));
        }

        request.setAttribute("paiements", tous);
        request.getRequestDispatcher("/WEB-INF/views/agent/paiements.jsp")
               .forward(request, response);
    }
}
