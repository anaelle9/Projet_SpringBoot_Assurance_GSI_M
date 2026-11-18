
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.assurance.model.TypeAssurance" %>

<%!
    // Eviter que du texte soit interprete comme du HTML
    public String afficher(String texte) {
        if (texte == null) return "";

        return texte.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
%>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Gestion des assurances</title>
</head>
<body>

    <h1>Administration - Assurances</h1>

    <p>
        <a href="<%= request.getContextPath() %>/admin/utilisateurs">
            Retour aux utilisateurs
        </a>
    </p>

    <h2>Liste des assurances</h2>

    <%
        List<TypeAssurance> assurances =
            (List<TypeAssurance>) request.getAttribute("assurances");

        if (assurances != null && !assurances.isEmpty()) {
    %>

    <table border="1" cellpadding="10">
        <tr>
            <th>ID</th>
            <th>Nom</th>
            <th>Description</th>
            <th>Prix de base</th>
            <th>Actions</th>
        </tr>

        <% for (TypeAssurance assurance : assurances) { %>
        <tr>
            <td><%= assurance.getId() %></td>
            <td><%= afficher(assurance.getNom()) %></td>
            <td><%= afficher(assurance.getDescription()) %></td>
            <td><%= assurance.getPrixDeBase() %> EUR</td>

            <td>
                <a href="<%= request.getContextPath() %>/admin/assurances?action=modifier&id=<%= assurance.getId() %>">
                    Modifier
                </a>

                <form action="<%= request.getContextPath() %>/admin/assurances"
                      method="post"
                      style="display:inline;"
                      onsubmit="return confirm('Voulez-vous supprimer cette assurance ?');">

                    <input type="hidden" name="action"
                           value="supprimerAssurance">

                    <input type="hidden" name="id"
                           value="<%= assurance.getId() %>">

                    <button type="submit">Supprimer</button>
                </form>
            </td>
        </tr>
        <% } %>
    </table>

    <% } else { %>
        <p>Aucune assurance disponible.</p>
    <% } %>


    <hr>

    <h2>Ajouter une assurance</h2>

    <form action="<%= request.getContextPath() %>/admin/assurances"
          method="post">

        <input type="hidden" name="action"
               value="ajouterAssurance">

        <p>
            Nom :
            <input type="text" name="nom"
                   maxlength="100" required>
        </p>

        <p>
            Description :
            <input type="text" name="description">
        </p>

        <p>
            Prix de base :
            <input type="number" name="prixDeBase"
                   min="0" step="0.01" required>
        </p>

        <button type="submit">Ajouter l'assurance</button>
    </form>


    <%
        TypeAssurance assuranceAModifier =
            (TypeAssurance) request.getAttribute("assuranceAModifier");

        if (assuranceAModifier != null) {
    %>

    <hr>

    <h2>Modifier une assurance</h2>

    <form action="<%= request.getContextPath() %>/admin/assurances"
          method="post">

        <input type="hidden" name="action"
               value="modifierAssurance">

        <input type="hidden" name="id"
               value="<%= assuranceAModifier.getId() %>">

        <p>
            Nom :
            <input type="text" name="nom"
                   maxlength="100"
                   value="<%= afficher(assuranceAModifier.getNom()) %>"
                   required>
        </p>

        <p>
            Description :
            <input type="text" name="description"
                   value="<%= afficher(assuranceAModifier.getDescription()) %>">
        </p>

        <p>
            Prix de base :
            <input type="number" name="prixDeBase"
                   min="0" step="0.01"
                   value="<%= assuranceAModifier.getPrixDeBase() %>"
                   required>
        </p>

        <button type="submit">
            Enregistrer les modifications
        </button>

        <a href="<%= request.getContextPath() %>/admin/assurances">
            Annuler
        </a>
    </form>

    <% } %>

</body>
</html>
