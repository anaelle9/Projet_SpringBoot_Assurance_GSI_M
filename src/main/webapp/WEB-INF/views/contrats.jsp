<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ page import="com.assurance.model.Contrat, com.assurance.model.StatutContrat, com.assurance.model.Utilisateur" %>
<%
    String ctx = request.getContextPath();
    Utilisateur u = (Utilisateur) session.getAttribute("currentUser");
    @SuppressWarnings("unchecked")
    List<Contrat> contrats = (List<Contrat>) request.getAttribute("contrats");
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    String msg = request.getParameter("msg");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Mes Contrats - Portail Assurance</title>
    <style>
        * {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
        }
        body {
            background-color: #f8fafc;
            color: #1e293b;
            min-height: 100vh;
        }
        .navbar {
            background: #ffffff;
            border-bottom: 1px solid #e2e8f0;
            padding: 16px 32px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 12px;
        }
        .navbar-brand {
            font-size: 18px;
            font-weight: 700;
            color: #0f172a;
            text-decoration: none;
        }
        .nav-links {
            display: flex;
            align-items: center;
            gap: 16px;
            flex-wrap: wrap;
        }
        .nav-link {
            color: #334155;
            text-decoration: none;
            font-size: 14px;
            font-weight: 600;
            padding: 8px 12px;
            border-radius: 6px;
            transition: background-color 0.2s, color 0.2s;
        }
        .nav-link:hover {
            background-color: #f1f5f9;
            color: #0f172a;
        }
        .nav-link.active {
            background-color: #e0e7ff;
            color: #3730a3;
        }
        .btn-logout {
            background-color: #fee2e2;
            color: #dc2626;
            border: 1px solid #fecaca;
            padding: 10px 20px;
            border-radius: 8px;
            text-decoration: none;
            font-size: 14px;
            font-weight: 700;
            display: inline-block;
            transition: all 0.2s ease-in-out;
        }
        .btn-logout:hover {
            background-color: #dc2626;
            color: #ffffff;
        }
        .container {
            max-width: 960px;
            margin: 40px auto;
            padding: 0 20px;
        }
        .card {
            background: #ffffff;
            border-radius: 12px;
            border: 1px solid #e2e8f0;
            padding: 28px;
            box-shadow: 0 2px 6px rgba(0, 0, 0, 0.04);
            margin-bottom: 24px;
        }
        .header-row {
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 16px;
            margin-bottom: 24px;
        }
        .page-title {
            font-size: 22px;
            font-weight: 700;
            color: #0f172a;
            margin-bottom: 4px;
        }
        .page-subtitle {
            font-size: 14px;
            color: #64748b;
        }
        .btn-action {
            display: inline-flex;
            align-items: center;
            background-color: #2563eb;
            color: #ffffff;
            padding: 10px 18px;
            border-radius: 6px;
            text-decoration: none;
            font-size: 14px;
            font-weight: 600;
            border: none;
            cursor: pointer;
            transition: background-color 0.2s;
        }
        .btn-action:hover {
            background-color: #1d4ed8;
        }
        .btn-resilier {
            background-color: #fef2f2;
            color: #dc2626;
            border: 1px solid #fecaca;
            padding: 6px 12px;
            border-radius: 6px;
            font-size: 12px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.2s;
        }
        .btn-resilier:hover {
            background-color: #dc2626;
            color: #ffffff;
        }
        .alert {
            padding: 14px 16px;
            border-radius: 8px;
            font-size: 14px;
            margin-bottom: 20px;
            font-weight: 500;
        }
        .alert-success {
            background-color: #dcfce7;
            color: #166534;
            border: 1px solid #bbf7d0;
        }
        .table-wrap {
            overflow-x: auto;
        }
        table {
            width: 100%;
            border-collapse: collapse;
            font-size: 14px;
        }
        th, td {
            padding: 12px 14px;
            border-bottom: 1px solid #e2e8f0;
            text-align: left;
            vertical-align: middle;
        }
        th {
            background-color: #f8fafc;
            color: #475569;
            font-size: 12px;
            text-transform: uppercase;
            letter-spacing: 0.5px;
            font-weight: 700;
        }
        tr:hover td {
            background-color: #f8fafc;
        }
        .badge {
            display: inline-block;
            padding: 4px 10px;
            border-radius: 12px;
            font-size: 12px;
            font-weight: 700;
        }
        .badge-ACTIF { background-color: #dcfce7; color: #166534; }
        .badge-EN_ATTENTE { background-color: #fef3c7; color: #92400e; }
        .badge-SUSPENDU, .badge-RESILIE, .badge-EXPIRE { background-color: #fee2e2; color: #991b1b; }
        .empty-state {
            text-align: center;
            padding: 36px 16px;
            color: #64748b;
            font-size: 15px;
            background-color: #f8fafc;
            border-radius: 8px;
            border: 1px dashed #cbd5e1;
        }
    </style>
</head>
<body>

    <nav class="navbar">
        <a href="<%= ctx %>/dashboard" class="navbar-brand">Portail Assurance</a>
        <div class="nav-links">
            <a href="<%= ctx %>/dashboard" class="nav-link">Tableau de bord</a>
            <a href="<%= ctx %>/client/contrats" class="nav-link active">Mes contrats</a>
            <a href="<%= ctx %>/client/paiements" class="nav-link">Mes paiements</a>
            <a href="<%= ctx %>/logout" class="btn-logout">Se déconnecter</a>
        </div>
    </nav>

    <div class="container">
        <% if ("souscription_ok".equals(msg) || "success".equals(request.getParameter("souscription"))) { %>
            <div class="alert alert-success">
                Votre demande de souscription a bien été enregistrée. Votre contrat est en attente de validation.
            </div>
        <% } else if ("resiliation_ok".equals(msg)) { %>
            <div class="alert alert-success">
                Votre contrat a bien été résilié.
            </div>
        <% } %>

        <div class="card">
            <div class="header-row">
                <div>
                    <h1 class="page-title">Mes contrats d'assurance</h1>
                    <p class="page-subtitle">Consultez vos polices d'assurance et souscrivez une nouvelle couverture</p>
                </div>
                <a href="<%= ctx %>/client/souscrire" class="btn-action">
                    + Souscrire un contrat
                </a>
            </div>

            <% if (contrats == null || contrats.isEmpty()) { %>
                <div class="empty-state">
                    Vous n'avez aucun contrat d'assurance pour le moment.
                </div>
            <% } else { %>
                <div class="table-wrap">
                    <table>
                        <thead>
                            <tr>
                                <th>N° Contrat</th>
                                <th>Formule</th>
                                <th>Date début</th>
                                <th>Date fin</th>
                                <th>Prime annuelle</th>
                                <th>Statut</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Contrat c : contrats) {
                                StatutContrat st = c.getStatut();
                                String statutStr = (st != null) ? st.name() : "EN_ATTENTE";
                                boolean resiliable = (st == StatutContrat.ACTIF || st == StatutContrat.EN_ATTENTE);
                            %>
                                <tr>
                                    <td><strong><%= c.getNumeroContrat() %></strong></td>
                                    <td><%= (c.getTypeAssurance() != null) ? c.getTypeAssurance().getNom() : "-" %></td>
                                    <td><%= (c.getDateDebut() != null) ? c.getDateDebut().format(fmt) : "-" %></td>
                                    <td><%= (c.getDateFin() != null) ? c.getDateFin().format(fmt) : "-" %></td>
                                    <td><strong><%= String.format("%.2f €", c.getPrime()) %></strong></td>
                                    <td>
                                        <span class="badge badge-<%= statutStr %>"><%= statutStr %></span>
                                    </td>
                                    <td>
                                        <% if (resiliable) { %>
                                            <form action="<%= ctx %>/client/contrats" method="post" style="display:inline;"
                                                  onsubmit="return confirm('Confirmer la résiliation du contrat <%= c.getNumeroContrat() %> ?');">
                                                <input type="hidden" name="action" value="resilier">
                                                <input type="hidden" name="contratId" value="<%= c.getId() %>">
                                                <button type="submit" class="btn-resilier">Résilier</button>
                                            </form>
                                        <% } else { %>
                                            <span style="color: #94a3b8; font-size: 12px;">-</span>
                                        <% } %>
                                    </td>
                                </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            <% } %>
        </div>
    </div>

</body>
</html>