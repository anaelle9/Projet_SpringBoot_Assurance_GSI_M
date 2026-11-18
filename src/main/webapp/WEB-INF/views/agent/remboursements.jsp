<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.assurance.model.Paiement" %>
<%
    List<Paiement> paiements = (List<Paiement>) request.getAttribute("paiements");
    String flash = (String) request.getAttribute("flashMessage");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Remboursements - Assurance</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
    <header class="navbar">
        <a class="navbar-brand" href="<%= ctx %>/dashboard">Portail Assurance</a>
        <nav class="nav-links">
            <a href="<%= ctx %>/dashboard">Tableau de bord</a>
            <a href="<%= ctx %>/agent/sinistres">Sinistres</a>
            <a href="<%= ctx %>/logout" class="btn-logout">Se déconnecter</a>
        </nav>
    </header>

    <main class="container">
        <section class="card">
            <div class="actions">
                <h2 style="margin-bottom: 0; flex: 1;">Remboursements</h2>
                <a class="btn-primary" href="<%= ctx %>/agent/paiements">Voir tous les paiements</a>
            </div>

            <% if (flash != null) { %>
                <div class="alert alert-success"><%= flash %></div>
            <% } %>

            <p class="muted" style="margin-bottom: 12px;">Paiements validés pouvant être remboursés :</p>
            <div class="table-wrap">
            <table>
                <thead>
                    <tr>
                        <th>Référence</th>
                        <th>Client</th>
                        <th>Contrat</th>
                        <th>Montant</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                <% if (paiements == null || paiements.isEmpty()) { %>
                    <tr><td colspan="5" class="muted">Aucun paiement validé.</td></tr>
                <% } else { for (Paiement p : paiements) { %>
                    <tr>
                        <td><%= p.getIdentifiantTransaction() %></td>
                        <td><%= p.getContrat().getClient().getPrenom() %> <%= p.getContrat().getClient().getNom() %></td>
                        <td><%= p.getContrat().getNumeroContrat() %></td>
                        <td><%= p.getMontant() %> €</td>
                        <td>
                            <form method="post" action="<%= ctx %>/agent/remboursements">
                                <input type="hidden" name="id" value="<%= p.getId() %>">
                                <button type="submit" class="btn-danger">Rembourser</button>
                            </form>
                        </td>
                    </tr>
                <% } } %>
                </tbody>
            </table>
            </div>
        </section>
    </main>
</body>
</html>
