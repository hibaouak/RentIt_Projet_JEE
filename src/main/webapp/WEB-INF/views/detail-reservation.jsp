<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>RentIt - Detail reservation</title>
</head>
<body>

<c:set var="proprietaire"
       value="${sessionScope.utilisateur.role eq 'PROPRIETAIRE'}" />

<h1>Reservation n° <c:out value="${reservation.id}" /></h1>

<c:if test="${param.success eq '1'}">
    <p>Operation effectuee avec succes.</p>
</c:if>

<h2>Informations</h2>

<ul>
    <li>
        Materiel :
        <c:out value="${reservation.annonce.titre}" />
    </li>
    <li>
        Locataire :
        <c:out value="${reservation.locataire.nom}" />
    </li>
    <li>
        Date de debut :
        <c:out value="${reservation.dateDebut}" />
    </li>
    <li>
        Date de fin :
        <c:out value="${reservation.dateFin}" />
    </li>
    <li>
        Statut :
        <c:out value="${reservation.statut}" />
    </li>
</ul>

<hr>
<h2>Caution simulee</h2>

<c:choose>
    <c:when test="${empty caution}">
        <p>Aucune caution definie.</p>

        <c:if test="${proprietaire
                      and reservation.statut eq 'CONFIRMEE'}">

            <form method="post"
                  action="${pageContext.request.contextPath}/cautions">

                <input type="hidden" name="action" value="creer">
                <input type="hidden" name="reservationId"
                       value="${reservation.id}">

                <label for="montant">Montant de la caution (DH)</label>
                <input type="number" id="montant" name="montant"
                       min="0.01" max="99999999.99"
                       step="0.01" required>

                <button type="submit">Definir la caution</button>
            </form>
        </c:if>
    </c:when>

    <c:otherwise>
        <p>
            Montant :
            <c:out value="${caution.montant}" /> DH
        </p>
        <p>
            Statut :
            <c:out value="${caution.statut}" />
        </p>

        <c:if test="${proprietaire
                      and caution.statut eq 'DEPOSEE'
                      and reservation.statut eq 'TERMINEE'}">

            <form method="post"
                  action="${pageContext.request.contextPath}/cautions">

                <input type="hidden" name="action" value="restituer">
                <input type="hidden" name="reservationId"
                       value="${reservation.id}">

                <button type="submit">Restituer la caution</button>
            </form>

            <p>La restitution est refusee si un litige reste ouvert.</p>
        </c:if>
    </c:otherwise>
</c:choose>

<hr>
<h2>Litiges</h2>

<c:if test="${empty litiges}">
    <p>Aucun litige pour cette reservation.</p>
</c:if>

<c:forEach items="${litiges}" var="l">
    <article>
        <h3>Litige n° <c:out value="${l.id}" /></h3>

        <p><c:out value="${l.description}" /></p>
        <p>Statut : <c:out value="${l.statut}" /></p>
        <p>Date : <c:out value="${l.dateCreation}" /></p>

        <c:if test="${proprietaire and l.statut eq 'OUVERT'}">
            <form method="post"
                  action="${pageContext.request.contextPath}/litiges">

                <input type="hidden" name="action" value="cloturer">
                <input type="hidden" name="reservationId"
                       value="${reservation.id}">
                <input type="hidden" name="litigeId" value="${l.id}">

                <button type="submit">Cloturer le litige</button>
            </form>
        </c:if>

        <hr>
    </article>
</c:forEach>

<c:if test="${proprietaire
              and (reservation.statut eq 'CONFIRMEE'
                   or reservation.statut eq 'TERMINEE')}">

    <h3>Signaler un probleme</h3>

    <form method="post"
          action="${pageContext.request.contextPath}/litiges">

        <input type="hidden" name="action" value="signaler">
        <input type="hidden" name="reservationId"
               value="${reservation.id}">

        <label for="description">Description du probleme</label><br>
        <textarea id="description" name="description"
                  rows="4" cols="50"
                  maxlength="2000" required></textarea><br><br>

        <button type="submit">Signaler le litige</button>
    </form>
</c:if>

<hr>

<c:choose>
    <c:when test="${proprietaire}">
        <a href="${pageContext.request.contextPath}/demandes">
            Retour aux demandes
        </a>
    </c:when>
    <c:otherwise>
        <a href="${pageContext.request.contextPath}/reservations">
            Retour a mes reservations
        </a>
    </c:otherwise>
</c:choose>

</body>
</html>