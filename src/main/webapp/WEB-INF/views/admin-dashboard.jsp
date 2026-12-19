<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">

<head>

  <meta charset="UTF-8">

  <meta name="viewport"
        content="width=device-width, initial-scale=1.0">

  <title>Administration | RentIt</title>

  <link rel="stylesheet"
        href="${pageContext.request.contextPath}/assets/css/style.css">

  <link rel="stylesheet"
        href="${pageContext.request.contextPath}/assets/css/espace.css">

  <link rel="stylesheet"
        href="${pageContext.request.contextPath}/assets/css/admin.css">

  <link rel="stylesheet"
        href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css">

</head>

<body>

<jsp:include page="components/navbar-admin.jsp"/>

<main class="container page-espace">

  <div class="admin-welcome">

    <div>

      <h1>Tableau de bord</h1>

      <p>

        Bienvenue,

        <c:out value="${sessionScope.utilisateur.nom}"/>

      </p>

    </div>

    <i class="fa-solid fa-shield-halved"></i>

  </div>

  <%-- INDICATEURS GLOBAUX --%>

  <div class="admin-kpi-grid">

    <article class="admin-kpi">

      <div class="kpi-icon">

        <i class="fa-solid fa-users"></i>

      </div>

      <p>Locataires</p>

      <h2>${stats.nbLocataires}</h2>

    </article>

    <article class="admin-kpi">

      <div class="kpi-icon">

        <i class="fa-solid fa-user-tie"></i>

      </div>

      <p>Propriétaires</p>

      <h2>${stats.nbProprietaires}</h2>

    </article>

    <article class="admin-kpi">

      <div class="kpi-icon">

        <i class="fa-solid fa-box-open"></i>

      </div>

      <p>Annonces actives</p>

      <h2>${stats.nbAnnoncesActives}</h2>

      <span class="muted">
                Sur ${stats.nbAnnonces} annonces
            </span>

    </article>

    <article class="admin-kpi">

      <div class="kpi-icon">

        <i class="fa-solid fa-calendar-check"></i>

      </div>

      <p>Réservations</p>

      <h2>${stats.nbReservations}</h2>

    </article>

    <article class="admin-kpi">

      <div class="kpi-icon icon-danger">

        <i class="fa-solid fa-triangle-exclamation"></i>

      </div>

      <p>Litiges ouverts</p>

      <h2>${stats.nbLitigesOuverts}</h2>

    </article>

    <article class="admin-kpi">

      <div class="kpi-icon">

        <i class="fa-solid fa-star"></i>

      </div>

      <p>Avis publiés</p>

      <h2>${stats.nbAvis}</h2>

    </article>

  </div>

  <%-- STATISTIQUES DES RESERVATIONS --%>

  <section class="espace-card">

    <h2>Répartition des réservations</h2>

    <c:set var="maximum"
           value="${stats.nbReservations gt 0
                        ? stats.nbReservations : 1}"/>

    <div class="stat-row">

      <div class="stat-label">

        <span>En attente</span>

        <strong>${stats.enAttente}</strong>

      </div>

      <progress class="stat-progress"
                value="${stats.enAttente}"
                max="${maximum}"
                style="--bar-color: #E5AB32;"
                aria-label="Réservations en attente">
      </progress>

    </div>

    <div class="stat-row">

      <div class="stat-label">

        <span>Confirmées</span>

        <strong>${stats.confirmees}</strong>

      </div>

      <progress class="stat-progress"
                value="${stats.confirmees}"
                max="${maximum}"
                style="--bar-color: #3E9C63;"
                aria-label="Réservations confirmées">
      </progress>

    </div>

    <div class="stat-row">

      <div class="stat-label">

        <span>Refusées</span>

        <strong>${stats.refusees}</strong>

      </div>

      <progress class="stat-progress"
                value="${stats.refusees}"
                max="${maximum}"
                style="--bar-color: #C74B50;"
                aria-label="Réservations refusées">
      </progress>

    </div>

    <div class="stat-row">

      <div class="stat-label">

        <span>Terminées</span>

        <strong>${stats.terminees}</strong>

      </div>

      <progress class="stat-progress"
                value="${stats.terminees}"
                max="${maximum}"
                style="--bar-color: #5279AC;"
                aria-label="Réservations terminées">
      </progress>

    </div>

  </section>

  <%-- ETAT DES LITIGES --%>

  <section class="espace-card">

    <h2>Suivi des litiges</h2>

    <c:choose>

      <c:when test="${stats.nbLitigesOuverts eq 0}">

        <div class="alert-success">

          Aucun litige en attente de traitement.

        </div>

      </c:when>

      <c:otherwise>

        <div class="admin-warning">

          <i class="fa-solid fa-triangle-exclamation"></i>

            ${stats.nbLitigesOuverts}
          litige(s) nécessitent votre attention.

        </div>

      </c:otherwise>

    </c:choose>

  </section>

</main>

</body>
</html>