<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.util.Map, com.assurance.model.Contrat, com.assurance.model.Paiement, com.assurance.model.ModePaiement, com.assurance.model.StatutPaiement" %>
<%
    List<Contrat> contrats = (List<Contrat>) request.getAttribute("contrats");
    Map<Long, List<Paiement>> paiementsParContrat = (Map<Long, List<Paiement>>) request.getAttribute("paiementsParContrat");
    String flash = (String) request.getAttribute("flashMessage");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Mes paiements - Assurance</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
    <header class="navbar no-print">
        <a class="navbar-brand" href="<%= ctx %>/dashboard">Portail Assurance</a>
        <nav class="nav-links">
            <a href="<%= ctx %>/dashboard">Tableau de bord</a>
            <a href="<%= ctx %>/logout" class="btn-logout">Se déconnecter</a>
        </nav>
    </header>

    <main class="container">
        <% if (flash != null) { %>
            <div class="alert alert-success"><%= flash %></div>
        <% } %>

        <section class="card">
            <h2>Effectuer un paiement</h2>
            <% if (contrats == null || contrats.isEmpty()) { %>
                <p class="muted">Vous n'avez aucun contrat : aucun paiement possible.</p>
            <% } else { %>
                <form method="post" action="<%= ctx %>/client/paiements">
                    <div class="form-row">
                        <div class="form-group">
                            <label for="contratId">Contrat</label>
                            <select name="contratId" id="contratId" class="form-control" required>
                                <% for (Contrat c : contrats) { %>
                                    <option value="<%= c.getId() %>"><%= c.getNumeroContrat() %> (<%= c.getTypeAssurance().getNom() %>)</option>
                                <% } %>
                            </select>
                        </div>
                        <div class="form-group">
                            <label for="montant">Montant (€)</label>
                            <input type="number" id="montant" name="montant" class="form-control" step="0.01" min="0.01" required>
                        </div>
                        <div class="form-group">
                            <label for="mode">Mode de paiement</label>
                            <select name="mode" id="mode" class="form-control" required>
                                <% for (ModePaiement m : ModePaiement.values()) { %>
                                    <option value="<%= m.name() %>"><%= m.name() %></option>
                                <% } %>
                            </select>
                        </div>
                        <button type="submit" class="btn-primary">Payer</button>
                    </div>
                </form>
            <% } %>
        </section>

        <section class="card">
            <h2>Mes paiements</h2>
            <% if (contrats == null || contrats.isEmpty()) { %>
                <p class="muted">Vous n'avez aucun contrat.</p>
            <% } else { for (Contrat c : contrats) { %>
                <h3>Contrat <%= c.getNumeroContrat() %> (<%= c.getTypeAssurance().getNom() %>)</h3>
                <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Référence</th>
                            <th>Montant</th>
                            <th>Échéance</th>
                            <th>Payé le</th>
                            <th>Mode</th>
                            <th>Statut</th>
                            <th>Quittance</th>
                        </tr>
                    </thead>
                    <tbody>
                    <% List<Paiement> liste = paiementsParContrat.get(c.getId());
                       if (liste == null || liste.isEmpty()) { %>
                        <tr><td colspan="7" class="muted">Aucun paiement pour ce contrat.</td></tr>
                    <% } else { for (Paiement p : liste) { %>
                        <tr>
                            <td><%= p.getIdentifiantTransaction() %></td>
                            <td><%= p.getMontant() %> €</td>
                            <td><%= p.getDateEcheance() %></td>
                            <td><%= p.getDatePaiement() == null ? "-" : p.getDatePaiement().toLocalDate() %></td>
                            <td><%= p.getModePaiement() %></td>
                            <td><span class="badge badge-<%= p.getStatut() %>"><%= p.getStatut() %></span></td>
                            <td>
                                <% if (p.getStatut() == StatutPaiement.VALIDE) { %>
                                    <a href="<%= ctx %>/client/quittance?id=<%= p.getId() %>">Voir</a>
                                <% } else { %>
                                    -
                                <% } %>
                            </td>
                        </tr>
                    <% } } %>
                    </tbody>
                </table>
                </div>
            <% } } %>
        </section>
    </main>
</body>
</html>
