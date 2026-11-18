
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.assurance.model.Utilisateur" %>
<%@ page import="com.assurance.model.Role" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Gestion des utilisateurs</title>
</head>
<body>

    <h1>Administration - Utilisateurs</h1>

    <h2>Liste des utilisateurs</h2>

    <%
        List<Utilisateur> utilisateurs =
            (List<Utilisateur>) request.getAttribute("utilisateurs");

        if (utilisateurs != null && !utilisateurs.isEmpty()) {
    %>

    <table border="1" cellpadding="10">
        <tr>
            <th>ID</th>
            <th>Nom</th>
            <th>Prenom</th>
            <th>Email</th>
            <th>Role</th>
            <th>Actions</th>
        </tr>

        <% for (Utilisateur user : utilisateurs) { %>
        <tr>
            <td><%= user.getId() %></td>
            <td><%= user.getNom() %></td>
            <td><%= user.getPrenom() %></td>
            <td><%= user.getEmail() %></td>
            <td><%= user.getRole() %></td>

            <td>
                <a href="<%= request.getContextPath() %>/admin/utilisateurs?action=modifier&id=<%= user.getId() %>">
                    Modifier
                </a>

                <% if (user.getRole() != Role.ADMIN) { %>
                    
				<form action="<%= request.getContextPath() %>/admin/utilisateurs"
				      method="post"
				      style="display:inline;"
				      onsubmit="return confirm('Voulez-vous vraiment supprimer cet utilisateur ?');">
				
				    <input type="hidden" name="action" value="supprimerUtilisateur">
				    <input type="hidden" name="id" value="<%= user.getId() %>">
				
				    <button type="submit">Supprimer</button>
				</form>

                <% } %>
            </td>
        </tr>
        <% } %>
    </table>

    <% } else { %>
        <p>Aucun utilisateur trouve.</p>
    <% } %>


    <hr>

    <h2>Ajouter un client</h2>

    <form action="<%= request.getContextPath() %>/admin/utilisateurs"
          method="post">

        <input type="hidden" name="action" value="ajouterClient">

        <p>
            Nom :
            <input type="text" name="nom" required>
        </p>

        <p>
            Prenom :
            <input type="text" name="prenom" required>
        </p>

        <p>
            Email :
            <input type="email" name="email" required>
        </p>

        <p>
            Mot de passe :
            <input type="password" name="motDePasse" required>
        </p>

        <p>
            Telephone :
            <input type="text" name="telephone">
        </p>

        <p>
            Adresse :
            <input type="text" name="adresse">
        </p>

        <p>
            Numero de securite sociale :
            <input type="text" name="numeroSecuriteSociale">
        </p>

        <button type="submit">Ajouter le client</button>

    </form>


    <%
        Utilisateur utilisateurAModifier =
            (Utilisateur) request.getAttribute("utilisateurAModifier");

        if (utilisateurAModifier != null) {
    %>

    <hr>

    <h2>Modifier un utilisateur</h2>

    <form action="<%= request.getContextPath() %>/admin/utilisateurs"
          method="post">

        <input type="hidden" name="action" value="modifierUtilisateur">

        <input type="hidden" name="id"
               value="<%= utilisateurAModifier.getId() %>">

        <p>
            Nom :
            <input type="text" name="nom"
                   value="<%= utilisateurAModifier.getNom() %>" required>
        </p>

        <p>
            Prenom :
            <input type="text" name="prenom"
                   value="<%= utilisateurAModifier.getPrenom() %>" required>
        </p>

        <p>
            Email :
            <input type="email" name="email"
                   value="<%= utilisateurAModifier.getEmail() %>" required>
        </p>

        <button type="submit">Enregistrer les modifications</button>

    </form>

    <% } %>
    
	<hr>
	
	<h2>Ajouter un agent</h2>
	
	<form action="<%= request.getContextPath() %>/admin/utilisateurs"
	      method="post">
	
	    <input type="hidden" name="action" value="ajouterAgent">
	
	    <p>
	        Nom :
	        <input type="text" name="nom" required>
	    </p>
	
	    <p>
	        Prenom :
	        <input type="text" name="prenom" required>
	    </p>
	
	    <p>
	        Email :
	        <input type="email" name="email" required>
	    </p>
	
	    <p>
	        Mot de passe :
	        <input type="password" name="motDePasse" required>
	    </p>
	
	    <p>
	        Matricule :
	        <input type="text" name="matricule" required>
	    </p>
	
	    <button type="submit">Ajouter l'agent</button>
	
	</form>
	    

</body>
</html>
