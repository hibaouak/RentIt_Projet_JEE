<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Gestion des litiges | RentIt</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/espace.css">
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/admin.css?v=2">
    <link rel="stylesheet"
          href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css">
</head>

<body class="admin-page">

<jsp:include page="components/navbar-admin.jsp"/>

<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<main class="container page-espace admin-main">

    <a class="back-link" href="${ctx}/admin">
        ← Retour au tableau de bord
    </a>

    <div class="admin-welcome">
        <div>
            <h1>Gestion des litiges</h1>
            <p>Consultez et traitez les litiges des utilisateurs.</p>
        </div>

        <i class="fa-solid fa-scale-balanced"></i>
    </div>

    <c:if test="${param.success eq '1'}">

        <div class="alert-success">
            Le litige a été clôturé avec succès.
        </div>

    </c:if>

    <div class="admin-filter-bar">

        <form method="get"
              action="${ctx}/admin/litiges"
              class="admin-filter-form admin-filter-simple">

            <div class="admin-filter-field">

                <label for="statut">Statut du litige</label>

                <select name="statut" id="statut">

                    <option value="TOUS"
                    ${statut eq 'TOUS' ? 'selected' : ''}>
                        Tous les litiges
                    </option>

                    <option value="OUVERT"
                    ${statut eq 'OUVERT' ? 'selected' : ''}>
                        Litiges ouverts
                    </option>

                    <option value="CLOTURE"
                    ${statut eq 'CLOTURE' ? 'selected' : ''}>
                        Litiges clôturés
                    </option>

                </select>

            </div>

            <button type="submit" class="btn btn-primary">
                <i class="fa-solid fa-filter"></i>
                Filtrer
            </button>

        </form>

        <span class="admin-result-count">
            ${fn:length(litiges)} litige(s)
        </span>

    </div>

    <c:choose>

        <c:when test="${empty litiges}">

            <div class="espace-card admin-empty">

                <i class="fa-solid fa-circle-check"></i>

                <h2>Aucun litige trouvé</h2>

                <p>Aucun litige ne correspond au filtre sélectionné.</p>

            </div>

        </c:when>

        <c:otherwise>

            <div class="admin-litiges-grid">

                <c:forEach var="litige" items="${litiges}">

                    <article class="espace-card admin-litige-card">

                        <div class="card-heading">

                            <div>

                                <span class="muted">
                                    Litige #${litige.id}
                                </span>

                                <h2>
                                    <c:out value="${litige.reservation.annonce.titre}"/>
                                </h2>

                            </div>

                            <span class="admin-status ${litige.statut eq 'OUVERT' ? 'admin-status-ouvert' : 'admin-status-cloture'}">

                                    ${litige.statut eq 'OUVERT' ? 'Ouvert' : 'Clôturé'}

                            </span>

                        </div>

                        <div class="admin-litige-info">

                            <div>
                                <span>Réservation</span>
                                <strong>#${litige.reservation.id}</strong>
                            </div>

                            <div>
                                <span>Propriétaire</span>
                                <strong>
                                    <c:out value="${litige.reservation.annonce.proprietaire.nom}"/>
                                </strong>
                            </div>

                            <div>
                                <span>Locataire</span>
                                <strong>
                                    <c:out value="${litige.reservation.locataire.nom}"/>
                                </strong>
                            </div>

                            <div>
                                <span>Date de création</span>
                                <strong>
                                    <c:out value="${litige.dateCreation}"/>
                                </strong>
                            </div>

                        </div>

                        <div class="admin-litige-description">

                            <h3>Description du problème</h3>

                            <p>
                                <c:out value="${litige.description}"/>
                            </p>

                        </div>

                        <c:if test="${litige.statut eq 'OUVERT'}">

                            <form method="post"
                                  action="${ctx}/admin/litiges"
                                  onsubmit="return confirm('Confirmer la clôture de ce litige ?');">

                                <input type="hidden"
                                       name="action"
                                       value="cloturer">

                                <input type="hidden"
                                       name="litigeId"
                                       value="${litige.id}">

                                <input type="hidden"
                                       name="csrfAdminLitige"
                                       value="<c:out value='${sessionScope.csrfAdminLitige}'/>">

                                <button type="submit"
                                        class="btn btn-primary">

                                    <i class="fa-solid fa-check"></i>

                                    Clôturer le litige

                                </button>

                            </form>

                        </c:if>

                    </article>

                </c:forEach>

            </div>

        </c:otherwise>

    </c:choose>

</main>

</body>
</html>