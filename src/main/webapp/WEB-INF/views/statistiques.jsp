<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Tableau de bord | RentIt</title>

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
            <span class="owner-eyebrow">Mon espace proprietaire</span>

            <h1>
                Bonjour,
                <c:out value="${sessionScope.utilisateur.nom}" />.
            </h1>

            <p class="owner-subtitle">
                Suivez vos annonces et vos demandes de location.
            </p>
        </div>

        <a class="btn btn-primary"
           href="${pageContext.request.contextPath}/annonces?action=ajouter">
            + Ajouter une annonce
        </a>
    </header>

    <section class="owner-stats" aria-label="Statistiques">

        <article class="owner-stat owner-stat-featured">
            <span class="owner-stat-label">Mes annonces</span>
            <strong class="owner-stat-value">
                <c:out value="${nbAnnonces}" />
            </strong>
        </article>

        <article class="owner-stat">
            <span class="owner-stat-label">Demandes en attente</span>
            <strong class="owner-stat-value">
                <c:out value="${enAttente}" />
            </strong>
        </article>

        <article class="owner-stat">
            <span class="owner-stat-label">Reservations confirmees</span>
            <strong class="owner-stat-value">
                <c:out value="${confirmees}" />
            </strong>
        </article>

        <article class="owner-stat">
            <span class="owner-stat-label">Locations terminees</span>
            <strong class="owner-stat-value">
                <c:out value="${terminees}" />
            </strong>
        </article>

    </section>

    <section class="owner-panel">
        <h2>Suivi des reservations</h2>

        <div class="owner-table-wrap">
            <table>
                <thead>
                <tr>
                    <th scope="col">Statut</th>
                    <th scope="col">Nombre</th>
                </tr>
                </thead>

                <tbody>
                <tr>
                    <td>En attente</td>
                    <td><c:out value="${enAttente}" /></td>
                </tr>
                <tr>
                    <td>Confirmees</td>
                    <td><c:out value="${confirmees}" /></td>
                </tr>
                <tr>
                    <td>Refusees</td>
                    <td><c:out value="${refusees}" /></td>
                </tr>
                <tr>
                    <td>Terminees</td>
                    <td><c:out value="${terminees}" /></td>
                </tr>
                </tbody>
            </table>
        </div>

        <div class="owner-actions">
            <a class="btn btn-primary"
               href="${pageContext.request.contextPath}/demandes">
                Consulter les demandes
            </a>

            <a class="btn btn-outline"
               href="${pageContext.request.contextPath}/export">
                Exporter en CSV
            </a>
        </div>
    </section>

</main>

</body>
</html>