package com.assurance.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.assurance.dao.ClientDAO;
import com.assurance.dao.ContratDAO;
import com.assurance.dao.TypeAssuranceDAO;
import com.assurance.model.Client;
import com.assurance.model.Contrat;
import com.assurance.model.StatutContrat;
import com.assurance.model.TypeAssurance;
import com.assurance.model.Utilisateur;

@WebServlet(urlPatterns = {"/client/contrats", "/client/souscrire"})
public class ClientServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ContratDAO contratDAO = new ContratDAO();
    private final TypeAssuranceDAO typeAssuranceDAO = new TypeAssuranceDAO();
    private final ClientDAO clientDAO = new ClientDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Utilisateur currentUser = (session != null) ? (Utilisateur) session.getAttribute("currentUser") : null;

        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getServletPath();

        if ("/client/souscrire".equals(path)) {
            List<TypeAssurance> typesAssurance = typeAssuranceDAO.findAllWithGaranties();
            request.setAttribute("typesAssurance", typesAssurance);
            request.getRequestDispatcher("/WEB-INF/views/souscrire.jsp").forward(request, response);
        } else {
            List<Contrat> contrats = contratDAO.findByClientId(currentUser.getId());
            request.setAttribute("contrats", contrats);
            request.getRequestDispatcher("/WEB-INF/views/contrats.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        Utilisateur currentUser = (session != null) ? (Utilisateur) session.getAttribute("currentUser") : null;

        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getServletPath();

        if ("/client/souscrire".equals(path)) {
            String typeIdParam = request.getParameter("typeAssuranceId");
            String dureeParam = request.getParameter("dureeMois");

            try {
                Long typeId = Long.parseLong(typeIdParam);
                int dureeMois = (dureeParam != null && !dureeParam.isEmpty()) ? Integer.parseInt(dureeParam) : 12;

                TypeAssurance typeAssurance = typeAssuranceDAO.findByIdWithGaranties(typeId);
                Client client = clientDAO.findById(currentUser.getId());

                if (typeAssurance == null || client == null) {
                    request.setAttribute("errorMessage", "Formule d'assurance ou profil client introuvable.");
                    request.setAttribute("typesAssurance", typeAssuranceDAO.findAllWithGaranties());
                    request.getRequestDispatcher("/WEB-INF/views/souscrire.jsp").forward(request, response);
                    return;
                }

                LocalDate dateDebut = LocalDate.now();
                LocalDate dateFin = dateDebut.plusMonths(dureeMois);
                String numeroContrat = "CTR-" + LocalDate.now().getYear() + "-"
                        + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

                Contrat nouveauContrat = new Contrat(
                        numeroContrat,
                        dateDebut,
                        dateFin,
                        typeAssurance.getPrixDeBase(),
                        client,
                        typeAssurance
                );
                nouveauContrat.setStatut(StatutContrat.EN_ATTENTE);

                if (typeAssurance.getGaranties() != null) {
                    nouveauContrat.setGaranties(new ArrayList<>(typeAssurance.getGaranties()));
                }

                contratDAO.save(nouveauContrat);
                response.sendRedirect(request.getContextPath() + "/client/contrats?msg=souscription_ok");

            } catch (NumberFormatException e) {
                request.setAttribute("errorMessage", "Paramètres de souscription invalides.");
                request.setAttribute("typesAssurance", typeAssuranceDAO.findAllWithGaranties());
                request.getRequestDispatcher("/WEB-INF/views/souscrire.jsp").forward(request, response);
            }
        } else if ("/client/contrats".equals(path)) {
            String action = request.getParameter("action");
            String contratIdParam = request.getParameter("contratId");

            if ("resilier".equals(action) && contratIdParam != null) {
                try {
                    Long contratId = Long.parseLong(contratIdParam);
                    Contrat contrat = contratDAO.findById(contratId);

                    if (contrat != null && contrat.getClient() != null
                            && contrat.getClient().getId().equals(currentUser.getId())) {
                        contrat.resilier();
                        contratDAO.update(contrat);
                        response.sendRedirect(request.getContextPath() + "/client/contrats?msg=resiliation_ok");
                        return;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            response.sendRedirect(request.getContextPath() + "/client/contrats");
        }
    }
}