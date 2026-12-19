<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>RentIt - Demandes recues</title>
</head>
<body>

<h1>Demandes recues</h1>

<p>
    <a href="${pageContext.request.contextPath}/statistiques">
        Tableau de bord
    </a> |
    <a href="${pageContext.request.contextPath}/annonces">
        Mes annonces
    </a>
</p>

<c:if test="${param.success eq '1'}">
    <p>Operation effectuee avec succes.</p>
</c:if>

<p><c:out value="${erreur}" /></p>

<c:if test="${empty reservations}">
    <p>Aucune demande recue pour votre materiel.</p>
</c:if>

<table border="1" cellpadding="8">
    <tr>
        <th>Numero</th>
        <th>Materiel</th>
        <th>Locataire</th>
        <th>Debut</th>
        <th>Fin</th>
        <th>Statut</th>
        <th>Actions</th>
    </tr>

    <c:forEach items="${reservations}" var="r">
        <tr>
            <td><c:out value="${r.id}" /></td>
            <td><c:out value="${r.annonce.titre}" /></td>
            <td><c:out value="${r.locataire.nom}" /></td>
            <td><c:out value="${r.dateDebut}" /></td>
            <td><c:out value="${r.dateFin}" /></td>
            <td><c:out value="${r.statut}" /></td>

            <td>
                <c:if test="${r.statut eq 'EN_ATTENTE'}">
                    <form method="post"
                          action="${pageContext.request.contextPath}/demandes">

                        <input type="hidden" name="id" value="${r.id}">

                        <button type="submit"
                                name="action" value="confirmer">
                            Confirmer
                        </button>

                        <button type="submit"
                                name="action" value="refuser">
                            Refuser
                        </button>
                    </form>
                </c:if>

                <c:if test="${r.statut eq 'CONFIRMEE'}">
                <p>
                    <a href="${pageContext.request.contextPath}/detail-reservation?id=${r.id}">
                        Voir les details
                    </a>
                </p>
                    <form method="post"
                          action="${pageContext.request.contextPath}/demandes">

                        <input type="hidden" name="id" value="${r.id}">
                        <input type="hidden" name="action" value="terminer">

                        <button type="submit">Terminer la location</button>
                    </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>
</table>

</body>
</html>