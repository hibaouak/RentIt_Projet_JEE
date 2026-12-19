<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="fr">
<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Mes annonces | RentIt</title>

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

            <span class="owner-eyebrow">
                Mon matériel
            </span>

            <h1>Mes annonces</h1>

            <p class="owner-subtitle">
                Publiez et gérez votre matériel en location.
            </p>

        </div>

        <a class="btn btn-primary"
           href="${pageContext.request.contextPath}/annonces?action=ajouter">

            + Ajouter une annonce

        </a>

    </header>

    <c:if test="${not empty erreur}">

        <div class="alert-error">
            <c:out value="${erreur}"/>
        </div>

    </c:if>

    <section class="owner-panel">

        <c:choose>

            <c:when test="${empty annonces}">

                <h2>Votre catalogue commence ici</h2>

                <p class="owner-subtitle">
                    Ajoutez votre première annonce pour proposer du matériel.
                </p>

            </c:when>

            <c:otherwise>

                <div class="owner-table-wrap"
                     role="region"
                     aria-label="Liste de mes annonces"
                     tabindex="0">

                    <table class="owner-annonces-table">

                        <thead>

                        <tr>

                            <th scope="col">Photo</th>
                            <th scope="col">Matériel</th>
                            <th scope="col">Description</th>
                            <th scope="col">Prix / jour</th>
                            <th scope="col">État</th>
                            <th scope="col">Actions</th>

                        </tr>

                        </thead>

                        <tbody>

                        <c:forEach items="${annonces}" var="a">

                            <tr>

                                <td>

                                    <c:choose>

                                        <c:when test="${not empty a.image}">

                                            <img class="owner-product-photo"
                                                 src="${pageContext.request.contextPath}/photos/<c:out value='${a.image}'/>"
                                                 alt="<c:out value='${a.titre}'/>"
                                                 loading="lazy">

                                        </c:when>

                                        <c:otherwise>

                                            <span class="owner-subtitle">
                                                Sans photo
                                            </span>

                                        </c:otherwise>

                                    </c:choose>

                                </td>

                                <td>

                                    <strong>
                                        <c:out value="${a.titre}"/>
                                    </strong>

                                </td>

                                <td>

                                    <c:out value="${a.description}"/>

                                </td>

                                <td>

                                    <fmt:formatNumber
                                            value="${a.prixParJour}"
                                            minFractionDigits="2"
                                            maxFractionDigits="2"/> DH

                                </td>

                                <td>

                                    <span class="owner-badge">

                                            ${a.active ? 'Active' : 'Retirée'}

                                    </span>

                                </td>

                                <td>

                                    <p>

                                        <a href="${pageContext.request.contextPath}/annonces?action=modifier&amp;id=${a.id}">

                                            Modifier

                                        </a>

                                    </p>

                                    <c:if test="${a.active}">

                                        <form method="post"
                                              action="${pageContext.request.contextPath}/annonces">

                                            <input type="hidden"
                                                   name="action"
                                                   value="retirer">

                                            <input type="hidden"
                                                   name="id"
                                                   value="${a.id}">

                                            <input type="hidden"
                                                   name="csrfAnnonce"
                                                   value="<c:out value='${sessionScope.csrfAnnonce}'/>">

                                            <button type="submit"
                                                    class="btn btn-outline">

                                                Retirer

                                            </button>

                                        </form>

                                    </c:if>

                                    <form method="post"
                                          action="${pageContext.request.contextPath}/supprimer-annonce"
                                          onsubmit="return confirm('Supprimer cette annonce ?');">

                                        <input type="hidden"
                                               name="id"
                                               value="${a.id}">

                                        <button type="submit"
                                                class="btn btn-danger">

                                            Supprimer

                                        </button>

                                    </form>

                                </td>

                            </tr>

                        </c:forEach>

                        </tbody>

                    </table>

                </div>

                <p class="owner-subtitle">
                    Sur petit écran, faites défiler le tableau horizontalement.
                </p>

                <p class="owner-subtitle">
                    Retirer masque une annonce du catalogue et conserve
                    son historique. La suppression dépend des conditions
                    du service.
                </p>

            </c:otherwise>

        </c:choose>

    </section>

</main>

</body>
</html>