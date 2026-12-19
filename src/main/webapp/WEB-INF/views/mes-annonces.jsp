<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>RentIt - Mes annonces</title>
</head>
<body>

<h1>Mes annonces</h1>

<p>
    <a href="${pageContext.request.contextPath}/statistiques">
        Tableau de bord
    </a> |
    <a href="${pageContext.request.contextPath}/demandes">
        Demandes recues
    </a>
</p>

<p>
    <a href="${pageContext.request.contextPath}/annonces?action=ajouter">
        Ajouter une annonce
    </a>
</p>

<p><c:out value="${erreur}" /></p>

<c:if test="${empty annonces}">
    <p>Vous n'avez aucune annonce.</p>
</c:if>

<table border="1" cellpadding="8">
    <tr>
        <th>Titre</th>
        <th>Description</th>
        <th>Prix par jour</th>
        <th>Etat</th>
        <th>Actions</th>
    </tr>

    <c:forEach items="${annonces}" var="a">
        <tr>
            <td><c:out value="${a.titre}" /></td>
            <td><c:out value="${a.description}" /></td>
            <td><c:out value="${a.prixParJour}" /> DH</td>
            <td>${a.active ? 'Active' : 'Retiree'}</td>

            <td>
                <a href="${pageContext.request.contextPath}/annonces?action=modifier&amp;id=${a.id}">
                    Modifier
                </a>

                <c:if test="${a.active}">
                    <form method="post"
                          action="${pageContext.request.contextPath}/annonces">

                        <input type="hidden" name="action" value="retirer">
                        <input type="hidden" name="id" value="${a.id}">

                        <button type="submit">Retirer du catalogue</button>
                    </form>
                </c:if>

                <form method="post"
                      action="${pageContext.request.contextPath}/supprimer-annonce"
                      onsubmit="return confirm('Supprimer cette annonce ?');">

                    <input type="hidden" name="id" value="${a.id}">

                    <button type="submit">Supprimer</button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>

</body>
</html>