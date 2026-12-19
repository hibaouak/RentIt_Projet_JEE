<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Demandes recues | RentIt</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/proprietaire.css">
</head>

<body class="owner-page">

<%@ include file="components/navbar-proprietaire.jsp" %>

<main class="container owner-main">

    <header class="owner-heading">
        <div>
            <span class="owner-eyebrow">Mes locations</span>
            <h1>Demandes recues</h1>

            <p class="owner-subtitle">
                Consultez et traitez les demandes concernant votre materiel.
            </p>
        </div>
    </header>

    <c:if test="${param.success eq '1'}">
        <div class="owner-success">
            Operation effectuee avec succes.
        </div>
    </c:if>

    <c:if test="${not empty erreur}">
        <div class="alert-error">
            <c:out value="${erreur}" />
        </div>
    </c:if>

    <section class="owner-panel">

        <c:choose>
            <c:when test="${empty reservations}">
                <h2>Aucune demande pour le moment</h2>
                <p class="owner-subtitle">
                    Les demandes de location apparaitront ici.
                </p>
            </c:when>

            <c:otherwise>
                <div class="owner-table-wrap">
                    <table>
                        <thead>
                        <tr>
                            <th scope="col">Numero</th>
                            <th scope="col">Materiel</th>
                            <th scope="col">Locataire</th>
                            <th scope="col">Periode</th>
                            <th scope="col">Statut</th>
                            <th scope="col">Actions</th>
                        </tr>
                        </thead>

                        <tbody>
                        <c:forEach items="${reservations}" var="r">
                            <tr>
                                <td>#<c:out value="${r.id}" /></td>

                                <td>
                                    <strong>
                                        <c:out value="${r.annonce.titre}" />
                                    </strong>
                                </td>

                                <td>
                                    <c:out value="${r.locataire.nom}" />
                                </td>

                                <td>
                                    Du <c:out value="${r.dateDebut}" /><br>
                                    au <c:out value="${r.dateFin}" />
                                </td>

                                <td>
                                    <span class="owner-badge">
                                        <c:out value="${r.statut}" />
                                    </span>
                                </td>

                                <td>
                                    <p>
                                        <a href="${pageContext.request.contextPath}/detail-reservation?id=${r.id}">
                                            Voir les details
                                        </a>
                                    </p>

                                    <c:if test="${r.statut eq 'EN_ATTENTE'}">
                                        <form method="post"
                                              action="${pageContext.request.contextPath}/demandes">

                                            <input type="hidden"
                                                   name="id" value="${r.id}">

                                            <button type="submit"
                                                    name="action"
                                                    value="confirmer">
                                                Confirmer
                                            </button>

                                            <button type="submit"
                                                    name="action"
                                                    value="refuser"
                                                    class="btn btn-outline">
                                                Refuser
                                            </button>
                                        </form>
                                    </c:if>

                                    <c:if test="${r.statut eq 'CONFIRMEE'}">
                                        <form method="post"
                                              action="${pageContext.request.contextPath}/demandes">

                                            <input type="hidden"
                                                   name="id" value="${r.id}">
                                            <input type="hidden"
                                                   name="action" value="terminer">

                                            <button type="submit">
                                                Terminer
                                            </button>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>

                <p class="owner-subtitle">
                    Une location peut etre terminee uniquement apres
                    sa date de fin. La confirmation verifie la disponibilite.
                </p>
            </c:otherwise>
        </c:choose>

    </section>
</main>

</body>
</html>