<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.assurance.model.Utilisateur, com.assurance.model.Role" %>
<%
    Utilisateur u = (Utilisateur) session.getAttribute("currentUser");
    Role role = (u != null) ? u.getRole() : null;
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Tableau de bord - Assurance</title>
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
        }
        .navbar-brand {
            font-size: 18px;
            font-weight: 700;
            color: #0f172a;
            display: flex;
            align-items: center;
            gap: 8px;
        }
        .btn-logout {
            background-color: #fee2e2;
            color: #dc2626;
            border: 1px solid #fecaca;
            padding: 12px 24px;
            border-radius: 8px;
            text-decoration: none;
            font-size: 15px;
            font-weight: 700;
            display: inline-block;
            transition: all 0.2s ease-in-out;
        }
        .btn-logout:hover {
            background-color: #dc2626;
            color: #ffffff;
        }
        .container {
            max-width: 800px;
            margin: 40px auto;
            padding: 0 20px;
        }
        .profile-card {
            background: #ffffff;
            border-radius: 12px;
            border: 1px solid #e2e8f0;
            padding: 28px;
            box-shadow: 0 2px 6px rgba(0, 0, 0, 0.04);
            margin-bottom: 24px;
        }
        .welcome-title {
            font-size: 22px;
            font-weight: 700;
            color: #0f172a;
            margin-bottom: 8px;
        }
        .welcome-subtitle {
            font-size: 14px;
            color: #64748b;
            margin-bottom: 24px;
        }
        .info-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 16px;
            margin-top: 16px;
        }
        .info-item {
            background-color: #f8fafc;
            border: 1px solid #f1f5f9;
            padding: 16px;
            border-radius: 8px;
        }
        .info-label {
            font-size: 12px;
            text-transform: uppercase;
            letter-spacing: 0.5px;
            color: #64748b;
            font-weight: 600;
            margin-bottom: 4px;
        }
        .info-value {
            font-size: 15px;
            font-weight: 600;
            color: #1e293b;
        }
        .role-badge {
            display: inline-block;
            background-color: #e0e7ff;
            color: #3730a3;
            padding: 4px 10px;
            border-radius: 12px;
            font-size: 12px;
            font-weight: 700;
            margin-top: 2px;
        }
        .actions-card {
            background: #ffffff;
            border-radius: 12px;
            border: 1px solid #e2e8f0;
            padding: 24px;
            box-shadow: 0 2px 6px rgba(0, 0, 0, 0.04);
        }
        .actions-title {
            font-size: 16px;
            font-weight: 700;
            color: #0f172a;
            margin-bottom: 16px;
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
        <div class="navbar-brand">
            Portail Assurance
        </div>
        <a href="<%= ctx %>/logout" class="btn-logout">
            Se déconnecter
        </a>
    </nav>

    <div class="container">
        <div class="profile-card">
            <h1 class="welcome-title">Bienvenue, <%= (u != null) ? (u.getPrenom() + " " + u.getNom()) : "" %></h1>
            <p class="welcome-subtitle">Espace personnel et gestion de session active</p>

            <div class="info-grid">
                <div class="info-item">
                    <div class="info-label">Identifiant / Rôle</div>
                    <div class="info-value">
                        <span class="role-badge"><%= (role != null) ? role.name() : "-" %></span>
                    </div>
                </div>

                <div class="info-item">
                    <div class="info-label">Adresse email</div>
                    <div class="info-value"><%= (u != null) ? u.getEmail() : "" %></div>
                </div>
            </div>
        </div>

        <div class="actions-card">
            <h2 class="actions-title">Services disponibles</h2>
            <div class="action-links">
                
                <% if (role == Role.CLIENT) { %>
                    <a href="<%= ctx %>/client/paiements" class="btn-action">
                        Mes paiements &amp; quittances
                    </a>
                    <a href="<%= ctx %>/client/contrats" class="btn-action btn-action-secondary">
                        Mes contrats
                    </a>
                <% } %>

                <% if (role == Role.AGENT) { %>
                    <a href="<%= ctx %>/agent/remboursements" class="btn-action">
                        Gestion des remboursements
                    </a>
                    <a href="<%= ctx %>/agent/sinistres" class="btn-action btn-action-secondary">
                        Gestion des sinistres
                    </a>
                <% } %>

                <% if (role == Role.ADMIN) { %>
                    <a href="<%= ctx %>/admin/utilisateurs" class="btn-action">
                        Administration des utilisateurs
                    </a>
                    <a href="<%= ctx %>/agent/remboursements" class="btn-action btn-action-secondary">
                        Accès remboursements
                    </a>
                    <a href="<%= ctx %>/agent/sinistres" class="btn-action btn-action-secondary">
                        Accès sinistres
                    </a>
                <% } %>

            </div>
        </div>
    </div>

</body>
</html>