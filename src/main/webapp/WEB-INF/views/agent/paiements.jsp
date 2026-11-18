<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.assurance.model.Paiement" %>
<%
    List<Paiement> paiements = (List<Paiement>) request.getAttribute("paiements");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Tous les paiements - Assurance</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
    <header class="navbar">
        <a class="navbar-brand" href="<%= ctx %>/dashboard">Portail Assurance</a>
        <nav class="nav-links">
            <a href="<%= ctx %>/agent/remboursements">Remboursements</a>
            <a href="<%= ctx %>/dashboard">Tableau de bord</a>
            <a href="<%= ctx %>/agent/sinistres">Sinistres</a>
            <a href="<%= ctx %>/logout" class="btn-logout">Se déconnecter</a>
        </nav>
    </header>

    <main class="container wide">
        <section class="card">
            <h2>Tous les paiements</h2>
            <div class="table-wrap">
            <table>
                <thead>
                    <tr>
                        <th>Référence</th>
                        <th>Client</th>
                        <th>Contrat</th>
                        <th>Montant</th>
                        <th>Échéance</th>
                        <th>Payé le</th>
                        <th>Mode</th>
                        <th>Statut</th>
                    </tr>
                </thead>
                <tbody>
                <% if (paiements == null || paiements.isEmpty()) { %>
                    <tr><td colspan="8" class="muted">Aucun paiement.</td></tr>
                <% } else { for (Paiement p : paiements) { %>
                    <tr>
                        <td><%= p.getIdentifiantTransaction() %></td>
                        <td><%= p.getContrat().getClient().getPrenom() %> <%= p.getContrat().getClient().getNom() %></td>
                        <td><%= p.getContrat().getNumeroContrat() %></td>
                        <td><%= p.getMontant() %> €</td>
                        <td><%= p.getDateEcheance() %></td>
                        <td><%= p.getDatePaiement() == null ? "-" : p.getDatePaiement().toLocalDate() %></td>
                        <td><%= p.getModePaiement() %></td>
                        <td><span class="badge badge-<%= p.getStatut() %>"><%= p.getStatut() %></span></td>
                    </tr>
                <% } } %>
                </tbody>
            </table>
            </div>
        </section>
    </main>
</body>
</html>
