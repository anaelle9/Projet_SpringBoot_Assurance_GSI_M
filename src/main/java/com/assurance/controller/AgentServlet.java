package com.assurance.controller;

import java.io.IOException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.assurance.dao.SinistreDAO;
import com.assurance.model.Agent;
import com.assurance.model.Sinistre;
import com.assurance.model.StatutSinistre;
import com.assurance.model.Utilisateur;

/**
 * Espace agent : consultation et traitement des sinistres.
 *
 * GET  /agent/sinistres              -> liste (filtrable avec ?statut=...)
 * GET  /agent/sinistres?id=X         -> liste + fiche de traitement du sinistre X
 * POST /agent/sinistres              -> action sur un sinistre (analyser, valider, rejeter, indemniser)
 *
 * Cycle de vie : DECLARE -> EN_ANALYSE -> ACCEPTE -> INDEMNISE
 *                                     \-> REFUSE
 *
 * Protégée par AuthFilter (/agent/*) : accessible aux agents et aux admins.
 */
@WebServlet("/agent/sinistres")
public class AgentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final SinistreDAO sinistreDAO = new SinistreDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Filtre par statut (optionnel)
        StatutSinistre filtre = parseStatut(request.getParameter("statut"));
        List<Sinistre> sinistres = sinistreDAO.findAllAvecDetails(filtre);

        // Compteurs par statut pour les onglets de filtre
        Map<StatutSinistre, Integer> compteurs = new EnumMap<>(StatutSinistre.class);
        for (StatutSinistre s : StatutSinistre.values()) {
            compteurs.put(s, 0);
        }
        List<Sinistre> tous = (filtre == null) ? sinistres : sinistreDAO.findAllAvecDetails(null);
        for (Sinistre s : tous) {
            compteurs.merge(s.getStatut(), 1, Integer::sum);
        }

        // Fiche de traitement d'un sinistre sélectionné
        String idParam = request.getParameter("id");
        if (idParam != null) {
            try {
                Sinistre selection = sinistreDAO.findByIdAvecDetails(Long.valueOf(idParam));
                if (selection == null) {
                    request.setAttribute("errorMessage", "Sinistre introuvable.");
                } else {
                    request.setAttribute("selection", selection);
                }
            } catch (NumberFormatException e) {
                request.setAttribute("errorMessage", "Identifiant de sinistre invalide.");
            }
        }

        request.setAttribute("sinistres", sinistres);
        request.setAttribute("compteurs", compteurs);
        request.setAttribute("totalSinistres", tous.size());
        request.setAttribute("filtre", filtre);

        // Message flash (lu puis effacé)
        HttpSession session = request.getSession(false);
        if (session != null) {
            request.setAttribute("flashMessage", session.getAttribute("flashMessage"));
            request.setAttribute("flashError", session.getAttribute("flashError"));
            session.removeAttribute("flashMessage");
            session.removeAttribute("flashError");
        }

        request.getRequestDispatcher("/WEB-INF/views/agent/gestion-sinistres.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        Utilisateur currentUser = (Utilisateur) session.getAttribute("currentUser");

        String action = request.getParameter("action");
        String commentaire = trimOrNull(request.getParameter("commentaire"));

        String message = null;
        String erreur = null;
        Long id = null;

        try {
            id = Long.valueOf(request.getParameter("id"));
            Sinistre sinistre = sinistreDAO.findByIdAvecDetails(id);

            if (sinistre == null) {
                erreur = "Sinistre introuvable.";
            } else {
                StatutSinistre statut = sinistre.getStatut();
                String num = sinistre.getNumeroSinistre();

                switch (action == null ? "" : action) {
                    case "analyser":
                        if (statut != StatutSinistre.DECLARE) {
                            erreur = "Seul un sinistre déclaré peut être pris en charge.";
                        } else {
                            sinistre.mettreAJourStatut(StatutSinistre.EN_ANALYSE);
                            message = "Sinistre " + num + " pris en charge.";
                        }
                        break;

                    case "valider":
                        if (statut != StatutSinistre.DECLARE && statut != StatutSinistre.EN_ANALYSE) {
                            erreur = "Ce sinistre a déjà été traité.";
                            break;
                        }
                        Double montant = parseMontant(request.getParameter("montantIndemnisation"));
                        if (montant == null || montant <= 0) {
                            erreur = "Veuillez saisir un montant d'indemnisation positif.";
                        } else {
                            sinistre.setMontantIndemnisation(montant);
                            sinistre.mettreAJourStatut(StatutSinistre.ACCEPTE);
                            message = "Sinistre " + num + " validé (indemnisation : "
                                    + String.format("%.2f €", montant) + ").";
                        }
                        break;

                    case "rejeter":
                        if (statut != StatutSinistre.DECLARE && statut != StatutSinistre.EN_ANALYSE) {
                            erreur = "Ce sinistre a déjà été traité.";
                        } else if (commentaire == null) {
                            erreur = "Un motif est obligatoire pour rejeter un sinistre.";
                        } else {
                            sinistre.setMontantIndemnisation(null);
                            sinistre.mettreAJourStatut(StatutSinistre.REFUSE);
                            message = "Sinistre " + num + " rejeté.";
                        }
                        break;

                    case "indemniser":
                        if (statut != StatutSinistre.ACCEPTE) {
                            erreur = "Seul un sinistre accepté peut être marqué comme indemnisé.";
                        } else {
                            sinistre.mettreAJourStatut(StatutSinistre.INDEMNISE);
                            message = "Sinistre " + num + " marqué comme indemnisé.";
                        }
                        break;

                    default:
                        erreur = "Action inconnue.";
                }

                if (erreur == null) {
                    if (commentaire != null) {
                        sinistre.setCommentaireAgent(commentaire);
                    }
                    // L'agent qui traite le dossier en devient l'instructeur (un admin n'est pas un Agent)
                    if (currentUser instanceof Agent agent) {
                        sinistre.setAgentInstructeur(agent);
                    }
                    sinistreDAO.update(sinistre);
                }
            }
        } catch (NumberFormatException | NullPointerException e) {
            erreur = "Sinistre invalide.";
        }

        if (message != null) session.setAttribute("flashMessage", message);
        if (erreur != null) session.setAttribute("flashError", erreur);

        String redirect = request.getContextPath() + "/agent/sinistres";
        if (id != null) {
            redirect += "?id=" + id;
        }
        response.sendRedirect(redirect);
    }

    private static StatutSinistre parseStatut(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return StatutSinistre.valueOf(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static Double parseMontant(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return Double.valueOf(value.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String trimOrNull(String value) {
        if (value == null) return null;
        String t = value.trim();
        return t.isEmpty() ? null : t;
    }
}
