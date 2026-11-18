<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.assurance.model.TypeAssurance, com.assurance.model.Garantie" %>
<%
    String ctx = request.getContextPath();
    @SuppressWarnings("unchecked")
    List<TypeAssurance> typesAssurance = (List<TypeAssurance>) request.getAttribute("typesAssurance");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Souscrire un contrat - Portail Assurance</title>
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
        .section-title {
            font-size: 16px;
            font-weight: 700;
            color: #0f172a;
            margin-bottom: 14px;
        }
        .alert-error {
            padding: 14px 16px;
            border-radius: 8px;
            font-size: 14px;
            margin-bottom: 20px;
            background-color: #fee2e2;
            color: #991b1b;
            border: 1px solid #fecaca;
        }
        .offers-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
            gap: 16px;
            margin-bottom: 28px;
        }
        .offer-card {
            background-color: #f8fafc;
            border: 2px solid #e2e8f0;
            border-radius: 10px;
            padding: 20px;
            cursor: pointer;
            transition: border-color 0.2s, background-color 0.2s;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
        }
        .offer-card:hover {
            border-color: #93c5fd;
            background-color: #ffffff;
        }
        .offer-header {
            font-weight: 700;
            font-size: 16px;
            color: #0f172a;
            display: flex;
            align-items: center;
            gap: 8px;
        }
        .offer-price {
            font-size: 20px;
            font-weight: 700;
            color: #2563eb;
            margin: 10px 0 8px;
        }
        .offer-desc {
            font-size: 13px;
            color: #64748b;
            line-height: 1.4;
        }
        .garanties-list {
            margin-top: 12px;
            padding-left: 18px;
            font-size: 13px;
            color: #334155;
        }
        .garanties-list li {
            margin-bottom: 4px;
        }
        .form-group {
            margin-bottom: 24px;
            max-width: 320px;
        }
        .form-group label {
            display: block;
            font-size: 13px;
            font-weight: 600;
            color: #475569;
            margin-bottom: 6px;
        }
        .form-control {
            width: 100%;
            padding: 10px 14px;
            border: 1px solid #cbd5e1;
            border-radius: 6px;
            font-size: 14px;
            color: #1e293b;
            background-color: #ffffff;
            outline: none;
        }
        .form-control:focus {
            border-color: #2563eb;
            box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.15);
        }
        .action-links {
            display: flex;
            flex-wrap: wrap;
            gap: 12px;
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
        .btn-action-secondary {
            background-color: #f1f5f9;
            color: #334155;
            border: 1px solid #cbd5e1;
        }
        .btn-action-secondary:hover {
            background-color: #e2e8f0;
            color: #0f172a;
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
        <div class="card">
            <div class="header-row">
                <div>
                    <h1 class="page-title">Souscrire un nouveau contrat</h1>
                    <p class="page-subtitle">Sélectionnez une formule d'assurance adaptée à vos besoins</p>
                </div>
                <a href="<%= ctx %>/client/contrats" class="btn-action btn-action-secondary">
                    Retour à mes contrats
                </a>
            </div>

            <% if (request.getAttribute("errorMessage") != null) { %>
                <div class="alert-error">
                    <%= request.getAttribute("errorMessage") %>
                </div>
            <% } %>

            <% if (typesAssurance == null || typesAssurance.isEmpty()) { %>
                <div class="alert-error">
                    Aucune formule d'assurance n'est actuellement disponible au catalogue.
                </div>
            <% } else { %>
                <form action="<%= ctx %>/client/souscrire" method="post">
                    <h2 class="section-title">1. Choisissez votre formule d'assurance</h2>
                    <div class="offers-grid">
                        <% for (int i = 0; i < typesAssurance.size(); i++) {
                            TypeAssurance t = typesAssurance.get(i);
                        %>
                            <label class="offer-card">
                                <div>
                                    <div class="offer-header">
                                        <input type="radio" name="typeAssuranceId" value="<%= t.getId() %>" <%= (i == 0) ? "checked" : "" %> required>
                                        <span><%= t.getNom() %></span>
                                    </div>
                                    <div class="offer-price">
                                        <%= String.format("%.2f € / an", t.getPrixDeBase()) %>
                                    </div>
                                    <p class="offer-desc">
                                        <%= (t.getDescription() != null) ? t.getDescription() : "" %>
                                    </p>

                                    <% if (t.getGaranties() != null && !t.getGaranties().isEmpty()) { %>
                                        <ul class="garanties-list">
                                            <% for (Garantie g : t.getGaranties()) { %>
                                                <li><%= g.getNom() %></li>
                                            <% } %>
                                        </ul>
                                    <% } %>
                                </div>
                            </label>
                        <% } %>
                    </div>

                    <h2 class="section-title">2. Durée d'engagement</h2>
                    <div class="form-group">
                        <label for="dureeMois">Durée initiale du contrat</label>
                        <select id="dureeMois" name="dureeMois" class="form-control">
                            <option value="12" selected>1 an (12 mois)</option>
                            <option value="24">2 ans (24 mois)</option>
                            <option value="36">3 ans (36 mois)</option>
                        </select>
                    </div>

                    <div class="action-links">
                        <button type="submit" class="btn-action">Valider la souscription</button>
                        <a href="<%= ctx %>/client/contrats" class="btn-action btn-action-secondary">Annuler</a>
                    </div>
                </form>
            <% } %>
        </div>
    </div>

</body>
</html>