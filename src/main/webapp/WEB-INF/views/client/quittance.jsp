<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.assurance.model.Paiement" %>
<%
    Paiement p = (Paiement) request.getAttribute("paiement");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quittance - Assurance</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
    <header class="navbar no-print">
        <a class="navbar-brand" href="<%= ctx %>/dashboard">Portail Assurance</a>
        <nav class="nav-links">
            <a href="<%= ctx %>/client/paiements">Mes paiements</a>
            <a href="<%= ctx %>/logout" class="btn-logout">Se déconnecter</a>
        </nav>
    </header>

    <main class="container">
        <section class="card quittance">
            <h2>Quittance de paiement</h2>
            <dl>
                <dt>Référence</dt><dd><%= p.getIdentifiantTransaction() %></dd>
                <dt>Client</dt><dd><%= p.getContrat().getClient().getPrenom() %> <%= p.getContrat().getClient().getNom() %></dd>
                <dt>Contrat</dt><dd><%= p.getContrat().getNumeroContrat() %> (<%= p.getContrat().getTypeAssurance().getNom() %>)</dd>
                <dt>Montant payé</dt><dd><%= p.getMontant() %> €</dd>
                <dt>Date d'échéance</dt><dd><%= p.getDateEcheance() %></dd>
                <dt>Date de paiement</dt><dd><%= p.getDatePaiement() == null ? "-" : p.getDatePaiement().toLocalDate() %></dd>
                <dt>Mode de paiement</dt><dd><%= p.getModePaiement() %></dd>
                <dt>Statut</dt><dd><span class="badge badge-<%= p.getStatut() %>"><%= p.getStatut() %></span></dd>
            </dl>
            <div class="actions no-print" style="margin-top: 24px;">
                <button class="btn-primary" onclick="window.print()">Imprimer</button>
                <a class="btn-secondary" href="<%= ctx %>/client/paiements">Retour</a>
            </div>
        </section>
    </main>
</body>
</html>
