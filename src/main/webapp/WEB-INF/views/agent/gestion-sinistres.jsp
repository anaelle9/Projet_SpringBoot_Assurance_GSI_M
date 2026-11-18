<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.util.Map, java.util.Locale" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ page import="com.assurance.model.Sinistre, com.assurance.model.StatutSinistre, com.assurance.model.Client, com.assurance.model.Agent" %>
<%!
    // Échappement HTML : protège la page contre l'injection de code (XSS)
    private static String esc(Object value) {
        if (value == null) return "";
        String s = value.toString();
        StringBuilder sb = new StringBuilder(s.length());
        for (char ch : s.toCharArray()) {
            switch (ch) {
                case '<': sb.append("&lt;"); break;
                case '>': sb.append("&gt;"); break;
                case '&': sb.append("&amp;"); break;
                case '"': sb.append("&quot;"); break;
                case '\'': sb.append("&#39;"); break;
                default: sb.append(ch);
            }
        }
        return sb.toString();
    }

    private static String euros(Double montant) {
        return (montant == null) ? "-" : String.format("%.2f €", montant);
    }

    private static String libelle(Object e) {
        return (e == null) ? "-" : e.toString().replace('_', ' ');
    }
%>
<%
    String ctx = request.getContextPath();
    @SuppressWarnings("unchecked")
    List<Sinistre> sinistres = (List<Sinistre>) request.getAttribute("sinistres");
    @SuppressWarnings("unchecked")
    Map<StatutSinistre, Integer> compteurs = (Map<StatutSinistre, Integer>) request.getAttribute("compteurs");
    Integer total = (Integer) request.getAttribute("totalSinistres");
    StatutSinistre filtre = (StatutSinistre) request.getAttribute("filtre");
    Sinistre sel = (Sinistre) request.getAttribute("selection");
    String flash = (String) request.getAttribute("flashMessage");
    String flashError = (String) request.getAttribute("flashError");
    String errorMessage = (String) request.getAttribute("errorMessage");
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    String filtreParam = (filtre != null) ? "&statut=" + filtre.name() : "";
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Gestion des sinistres - Assurance</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
    <style>
        .page-title { font-size: 22px; font-weight: 700; color: #0f172a; margin-bottom: 8px; }
        .page-subtitle { font-size: 14px; color: #64748b; margin-bottom: 24px; }
        .header-row { display: flex; justify-content: space-between; align-items: flex-start; flex-wrap: wrap; gap: 16px; }
        tr.ligne-active td { background-color: #eef2ff; }
        .btn-small { padding: 6px 12px; font-size: 13px; }
        .texte-bloc {
            white-space: pre-line; font-size: 14px; line-height: 1.5; color: #334155;
            background-color: #f8fafc; border: 1px solid #f1f5f9; border-radius: 8px;
            padding: 14px 16px; margin-bottom: 8px;
        }
        .decision-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(280px, 1fr)); gap: 16px; margin-top: 20px; }
        .decision { border: 1px solid #e2e8f0; border-radius: 8px; padding: 20px; display: flex; flex-direction: column; gap: 14px; }
        .decision h3 { margin: 0; }
        .decision-ok { border-top: 4px solid #16a34a; }
        .decision-ko { border-top: 4px solid #dc2626; }
        .decision button { align-self: flex-start; }
        textarea.form-control { resize: vertical; font-family: inherit; }
        .empty-state {
            text-align: center; padding: 36px 16px; color: #64748b; font-size: 15px;
            background-color: #f8fafc; border-radius: 8px; border: 1px dashed #cbd5e1;
        }
    </style>
</head>
<body>
    <header class="navbar">
        <a class="navbar-brand" href="<%= ctx %>/dashboard">Portail Assurance</a>
        <nav class="nav-links">
            <a href="<%= ctx %>/dashboard">Tableau de bord</a>
            <a href="<%= ctx %>/agent/remboursements">Remboursements</a>
            <a href="<%= ctx %>/agent/paiements">Paiements</a>
            <a href="<%= ctx %>/logout" class="btn-logout">Se déconnecter</a>
        </nav>
    </header>

    <main class="container wide">

        <% if (flash != null) { %>
            <div class="alert alert-success"><%= esc(flash) %></div>
        <% } %>
        <% if (flashError != null) { %>
            <div class="alert alert-error"><%= esc(flashError) %></div>
        <% } %>
        <% if (errorMessage != null) { %>
            <div class="alert alert-error"><%= esc(errorMessage) %></div>
        <% } %>

        <% if (sel != null) {
               Client cl = sel.getContrat().getClient();
               Agent ag = sel.getAgentInstructeur();
               StatutSinistre st = sel.getStatut();
               boolean enCours = (st == StatutSinistre.DECLARE || st == StatutSinistre.EN_ANALYSE);
        %>
        <!-- ===== Fiche de traitement du sinistre sélectionné ===== -->
        <section class="card">
            <div class="header-row">
                <div>
                    <h1 class="page-title">Sinistre <%= esc(sel.getNumeroSinistre()) %></h1>
                    <p class="page-subtitle">
                        <span class="badge badge-<%= st.name() %>"><%= libelle(st) %></span>
                        &nbsp;Déclaré le <%= (sel.getDateDeclaration() != null) ? sel.getDateDeclaration().format(fmt) : "-" %>
                    </p>
                </div>
                <a class="btn-action-secondary" href="<%= ctx %>/agent/sinistres<%= (filtre != null) ? "?statut=" + filtre.name() : "" %>">Fermer</a>
            </div>

            <div class="info-grid">
                <div class="info-item">
                    <div class="info-label">Assuré</div>
                    <div class="info-value"><%= esc(cl.getPrenom()) %> <%= esc(cl.getNom()) %></div>
                </div>
                <div class="info-item">
                    <div class="info-label">Contrat</div>
                    <div class="info-value"><%= esc(sel.getContrat().getNumeroContrat()) %> · <%= esc(sel.getContrat().getTypeAssurance().getNom()) %></div>
                </div>
                <div class="info-item">
                    <div class="info-label">Type de sinistre</div>
                    <div class="info-value"><%= libelle(sel.getTypeSinistre()) %></div>
                </div>
                <div class="info-item">
                    <div class="info-label">Survenu le</div>
                    <div class="info-value"><%= (sel.getDateSurvenance() != null) ? sel.getDateSurvenance().format(fmt) : "-" %></div>
                </div>
                <div class="info-item">
                    <div class="info-label">Montant estimé</div>
                    <div class="info-value"><%= euros(sel.getMontantEstime()) %></div>
                </div>
                <div class="info-item">
                    <div class="info-label">Indemnisation</div>
                    <div class="info-value"><%= euros(sel.getMontantIndemnisation()) %></div>
                </div>
            </div>

            <dl>
                <dt>Email de l'assuré</dt><dd><%= esc(cl.getEmail()) %></dd>
                <dt>Statut du contrat</dt><dd><%= libelle(sel.getContrat().getStatut()) %></dd>
                <dt>Pièces justificatives</dt><dd><%= (sel.getPiecesJustificatives() != null) ? esc(sel.getPiecesJustificatives()) : "<span class=\"muted\">Aucune</span>" %></dd>
                <dt>Agent instructeur</dt><dd><%= (ag != null) ? esc(ag.getPrenom() + " " + ag.getNom()) : "<span class=\"muted\">Non attribué</span>" %></dd>
            </dl>

            <h3>Description du client</h3>
            <p class="texte-bloc"><%= (sel.getDescription() != null) ? esc(sel.getDescription()) : "<span class=\"muted\">Aucune description.</span>" %></p>

            <% if (sel.getCommentaireAgent() != null) { %>
                <h3>Commentaire de l'agent</h3>
                <p class="texte-bloc"><%= esc(sel.getCommentaireAgent()) %></p>
            <% } %>

            <% if (enCours) { %>
                <% if (st == StatutSinistre.DECLARE) { %>
                    <form method="post" action="<%= ctx %>/agent/sinistres" style="margin-top: 20px;">
                        <input type="hidden" name="id" value="<%= sel.getId() %>">
                        <input type="hidden" name="action" value="analyser">
                        <button type="submit" class="btn-action-secondary">Prendre en charge (passer en analyse)</button>
                    </form>
                <% } %>

                <div class="decision-grid">
                    <form method="post" action="<%= ctx %>/agent/sinistres" class="decision decision-ok">
                        <h3>Valider le sinistre</h3>
                        <input type="hidden" name="id" value="<%= sel.getId() %>">
                        <input type="hidden" name="action" value="valider">
                        <div class="form-group">
                            <label for="montant">Montant d'indemnisation (€)</label>
                            <input id="montant" class="form-control" type="number" name="montantIndemnisation"
                                   step="0.01" min="0.01" required
                                   value="<%= (sel.getMontantEstime() != null) ? String.format(Locale.US, "%.2f", sel.getMontantEstime()) : "" %>">
                        </div>
                        <div class="form-group">
                            <label for="comOk">Commentaire (optionnel)</label>
                            <textarea id="comOk" class="form-control" name="commentaire" rows="2"></textarea>
                        </div>
                        <button type="submit" class="btn-action">Valider</button>
                    </form>

                    <form method="post" action="<%= ctx %>/agent/sinistres" class="decision decision-ko"
                          onsubmit="return confirm('Confirmer le rejet de ce sinistre ?');">
                        <h3>Rejeter le sinistre</h3>
                        <input type="hidden" name="id" value="<%= sel.getId() %>">
                        <input type="hidden" name="action" value="rejeter">
                        <div class="form-group">
                            <label for="comKo">Motif du rejet</label>
                            <textarea id="comKo" class="form-control" name="commentaire" rows="4" required></textarea>
                        </div>
                        <button type="submit" class="btn-danger">Rejeter</button>
                    </form>
                </div>
            <% } else if (st == StatutSinistre.ACCEPTE) { %>
                <form method="post" action="<%= ctx %>/agent/sinistres" style="margin-top: 20px;"
                      onsubmit="return confirm('Confirmer le versement de l\'indemnisation ?');">
                    <input type="hidden" name="id" value="<%= sel.getId() %>">
                    <input type="hidden" name="action" value="indemniser">
                    <button type="submit" class="btn-action">Marquer comme indemnisé</button>
                </form>
            <% } else { %>
                <p class="muted" style="margin-top: 20px;">Ce dossier est clôturé.</p>
            <% } %>
        </section>
        <% } %>

        <!-- ===== Liste des sinistres déclarés par les clients ===== -->
        <section class="card">
            <h1 class="page-title">Gestion des sinistres</h1>
            <p class="page-subtitle">Sinistres déclarés par les clients : consultez chaque dossier, puis validez-le ou rejetez-le</p>

            <!-- Compteurs par statut (même grille que le tableau de bord), cliquables pour filtrer -->
            <div class="info-grid">
                <a href="<%= ctx %>/agent/sinistres" class="info-item <%= (filtre == null) ? "active" : "" %>">
                    <div class="info-label">Tous</div>
                    <div class="info-value"><%= (total != null) ? total : 0 %></div>
                </a>
                <% for (StatutSinistre s : StatutSinistre.values()) { %>
                    <a href="<%= ctx %>/agent/sinistres?statut=<%= s.name() %>"
                       class="info-item <%= (s == filtre) ? "active" : "" %>">
                        <div class="info-label"><%= libelle(s) %></div>
                        <div class="info-value"><%= (compteurs != null) ? compteurs.get(s) : 0 %></div>
                    </a>
                <% } %>
            </div>

            <% if (sinistres == null || sinistres.isEmpty()) { %>
                <div class="empty-state">
                    Aucun sinistre<%= (filtre != null) ? " avec ce statut" : "" %> pour le moment.
                </div>
            <% } else { %>
                <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>N° sinistre</th>
                            <th>Client</th>
                            <th>Contrat</th>
                            <th>Type</th>
                            <th>Déclaré le</th>
                            <th>Estimé</th>
                            <th>Statut</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                    <% for (Sinistre s : sinistres) {
                           Client c = s.getContrat().getClient();
                           boolean actif = (sel != null && sel.getId().equals(s.getId()));
                           boolean aTraiter = (s.getStatut() == StatutSinistre.DECLARE || s.getStatut() == StatutSinistre.EN_ANALYSE);
                    %>
                        <tr<%= actif ? " class=\"ligne-active\"" : "" %>>
                            <td><strong><%= esc(s.getNumeroSinistre()) %></strong></td>
                            <td><%= esc(c.getPrenom()) %> <%= esc(c.getNom()) %></td>
                            <td><%= esc(s.getContrat().getNumeroContrat()) %></td>
                            <td><%= libelle(s.getTypeSinistre()) %></td>
                            <td><%= (s.getDateDeclaration() != null) ? s.getDateDeclaration().format(fmt) : "-" %></td>
                            <td><%= euros(s.getMontantEstime()) %></td>
                            <td><span class="badge badge-<%= s.getStatut().name() %>"><%= libelle(s.getStatut()) %></span></td>
                            <td>
                                <a href="<%= ctx %>/agent/sinistres?id=<%= s.getId() %><%= filtreParam %>"
                                   class="<%= aTraiter ? "btn-action" : "btn-action-secondary" %> btn-small">
                                    <%= aTraiter ? "Traiter" : "Voir" %>
                                </a>
                            </td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
                </div>
            <% } %>
        </section>
    </main>
</body>
</html>
