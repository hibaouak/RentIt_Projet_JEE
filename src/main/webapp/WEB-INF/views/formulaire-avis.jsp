<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Mon avis | RentIt</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/espace.css">
</head>

<body>

<jsp:include page="components/navbar-locataire.jsp"/>

<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<main class="container page-espace">

    <div class="form-narrow">

        <a class="back-link"
           href="${ctx}/detail-reservation?id=${reservationId}">
            ← Retour à la réservation
        </a>

        <div class="page-heading">

            <h1>
                ${mode eq 'modifier' ? 'Modifier mon avis' : 'Donner mon avis'}
            </h1>

            <p>Partagez votre expérience de location.</p>

        </div>

        <c:if test="${not empty erreur}">

            <div class="alert-error">
                <c:out value="${erreur}"/>
            </div>

        </c:if>

        <div class="espace-card">

            <h2>Votre expérience</h2>

            <form action="${ctx}/avis" method="post">

                <input type="hidden" name="reservationId"
                       value="${reservationId}">

                <input type="hidden" name="action" value="${mode}">

                <div class="field">

                    <label for="note">Votre note</label>

                    <select id="note" name="note" required>

                        <option value="">Choisir une note</option>

                        <c:forEach var="i" begin="1" end="5">

                            <option value="${i}"
                                ${not empty avis and avis.note eq i ? 'selected' : ''}>

                                    ${i}/5

                                <c:choose>
                                    <c:when test="${i eq 1}">- Très insatisfait</c:when>
                                    <c:when test="${i eq 2}">- Insatisfait</c:when>
                                    <c:when test="${i eq 3}">- Moyen</c:when>
                                    <c:when test="${i eq 4}">- Satisfait</c:when>
                                    <c:otherwise>- Excellent</c:otherwise>
                                </c:choose>

                            </option>

                        </c:forEach>

                    </select>

                </div>

                <div class="field">

                    <label for="commentaire">Votre commentaire</label>

                    <textarea id="commentaire"
                              name="commentaire"
                              rows="6"
                              placeholder="Comment s'est passée votre location ?"
                              required><c:out value="${avis.commentaire}"/></textarea>

                </div>

                <div class="action-row">

                    <button type="submit" class="btn btn-primary">

                        ${mode eq 'modifier'
                                ? 'Enregistrer les modifications'
                                : 'Publier mon avis'}

                    </button>

                    <a class="btn btn-outline"
                       href="${ctx}/reservations">
                        Annuler
                    </a>

                </div>

            </form>

        </div>

        <c:if test="${mode eq 'modifier'}">

            <div class="espace-card danger-zone">

                <h2>Supprimer mon avis</h2>

                <p>Cette action supprimera définitivement votre avis.</p>

                <form action="${ctx}/avis"
                      method="post"
                      onsubmit="return confirm('Supprimer définitivement cet avis ?');">

                    <input type="hidden" name="action" value="supprimer">

                    <input type="hidden" name="reservationId"
                           value="${reservationId}">

                    <button class="btn btn-danger" type="submit">
                        Supprimer mon avis
                    </button>

                </form>

            </div>

        </c:if>

    </div>

</main>

</body>
</html>