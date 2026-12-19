<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>RentIt - Espace proprietaire</title>
</head>
<body>

<h1>Tableau de bord proprietaire</h1>

<p>
    Bonjour
    <c:out value="${sessionScope.utilisateur.nom}" />
</p>

<nav>
    <a href="${pageContext.request.contextPath}/statistiques">
        Tableau de bord
    </a> |
    <a href="${pageContext.request.contextPath}/annonces">
        Mes annonces
    </a> |
    <a href="${pageContext.request.contextPath}/demandes">
        Demandes recues
    </a> |
    <a href="${pageContext.request.contextPath}/profil">
        Mon profil
    </a>
</nav>

<h2>Mes statistiques</h2>

<table border="1" cellpadding="8">
    <tr>
        <th>Indicateur</th>
        <th>Nombre</th>
    </tr>
    <tr>
        <td>Mes annonces</td>
        <td><c:out value="${nbAnnonces}" /></td>
    </tr>
    <tr>
        <td>Reservations en attente</td>
        <td><c:out value="${enAttente}" /></td>
    </tr>
    <tr>
        <td>Reservations confirmees</td>
        <td><c:out value="${confirmees}" /></td>
    </tr>
    <tr>
        <td>Reservations refusees</td>
        <td><c:out value="${refusees}" /></td>
    </tr>
    <tr>
        <td>Reservations terminees</td>
        <td><c:out value="${terminees}" /></td>
    </tr>
</table>

<p>
    <a href="${pageContext.request.contextPath}/export">
        Exporter les statistiques en CSV
    </a>
</p>

<form method="post"
      action="${pageContext.request.contextPath}/deconnexion">
    <button type="submit">Se deconnecter</button>
</form>

</body>
</html>