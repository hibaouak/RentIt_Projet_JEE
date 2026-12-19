<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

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

<c:set var="ctx"
       value="${pageContext.request.contextPath}"/>

<c:set var="total"
       value="${stats.nbReservations gt 0
                ? stats.nbReservations : 1}"/>

<c:set var="p1"
       value="${stats.confirmees * 100.0 / total}"/>

<c:set var="p2"
       value="${(stats.confirmees + stats.terminees) * 100.0 / total}"/>

<c:set var="p3"
       value="${(stats.confirmees + stats.terminees + stats.enAttente) * 100.0 / total}"/>

<main class="container page-espace admin-dashboard">

  <!-- Bienvenue -->

  <div class="admin-welcome">

    <div>

      <h1>Tableau de bord</h1>

      <p>

        Bienvenue,

        <strong>
          <c:out value="${sessionScope.utilisateur.nom}"/>
        </strong>

        . Voici l'état de votre plateforme.

      </p>

    </div>

    <i class="fa-solid fa-shield-halved"></i>

  </div>

  <!-- Indicateurs -->

  <div class="dashboard-kpi-grid">

    <a class="dashboard-kpi"
       href="${ctx}/admin/utilisateurs">

      <div class="dashboard-kpi-icon">

        <i class="fa-solid fa-users"></i>

      </div>

      <span class="dashboard-kpi-label">
                Membres inscrits
            </span>

      <h2>
        ${stats.nbLocataires + stats.nbProprietaires}
      </h2>

      <small>
        ${stats.nbLocataires} locataires ·
        ${stats.nbProprietaires} propriétaires
      </small>

    </a>

    <a class="dashboard-kpi"
       href="${ctx}/admin/annonces?statut=ACTIVE">

      <div class="dashboard-kpi-icon">

        <i class="fa-solid fa-box-open"></i>

      </div>

      <span class="dashboard-kpi-label">
                Annonces actives
            </span>

      <h2>
        ${stats.nbAnnoncesActives}
      </h2>

      <small>
        Sur ${stats.nbAnnonces} annonces
      </small>

    </a>

    <a class="dashboard-kpi"
       href="${ctx}/admin/reservations">

      <div class="dashboard-kpi-icon">

        <i class="fa-solid fa-calendar-check"></i>

      </div>

      <span class="dashboard-kpi-label">
                Réservations
            </span>

      <h2>
        ${stats.nbReservations}
      </h2>

      <small>
        ${stats.enAttente} en attente
      </small>

    </a>

    <a class="dashboard-kpi"
       href="${ctx}/admin/litiges?statut=OUVERT">

      <div class="dashboard-kpi-icon dashboard-icon-danger">

        <i class="fa-solid fa-scale-balanced"></i>

      </div>

      <span class="dashboard-kpi-label">
                Litiges ouverts
            </span>

      <h2>
        ${stats.nbLitigesOuverts}
      </h2>

      <small>
        ${stats.nbLitigesClotures} litiges clôturés
      </small>

    </a>

    <a class="dashboard-kpi"
       href="${ctx}/admin/avis">

      <div class="dashboard-kpi-icon dashboard-icon-gold">

        <i class="fa-solid fa-star"></i>

      </div>

      <span class="dashboard-kpi-label">
                Avis visibles
            </span>

      <h2>
        ${stats.nbAvis}
      </h2>

      <small>
        ${stats.nbAvisMasques} avis masqués
      </small>

    </a>

    <a class="dashboard-kpi"
       href="${ctx}/admin/utilisateurs?statut=SUSPENDU">

      <div class="dashboard-kpi-icon dashboard-icon-danger">

        <i class="fa-solid fa-user-lock"></i>

      </div>

      <span class="dashboard-kpi-label">
                Comptes suspendus
            </span>

      <h2>
        ${stats.nbComptesSuspendus}
      </h2>

      <small>
        Consulter les comptes
      </small>

    </a>

  </div>

  <!-- Graphiques et suivi -->

  <div class="dashboard-main-grid">

    <section class="espace-card dashboard-panel">

      <div class="dashboard-panel-heading">

        <div>

          <h2>Répartition des réservations</h2>

          <p>État global des locations</p>

        </div>

        <i class="fa-solid fa-chart-pie"></i>

      </div>

      <div class="dashboard-chart-layout">

        <div class="dashboard-donut
                            ${stats.nbReservations eq 0 ? 'donut-empty' : ''}"

             style="--p1:${p1}%;
                     --p2:${p2}%;
                     --p3:${p3}%;"

             role="img"

             aria-label="Réservations : ${stats.confirmees} confirmées,
                     ${stats.terminees} terminées,
                     ${stats.enAttente} en attente,
                     ${stats.refusees} refusées">

          <div class="dashboard-donut-center">

            <strong>${stats.nbReservations}</strong>

            <span>Réservations</span>

          </div>

        </div>

        <div class="dashboard-chart-legend">

          <div class="dashboard-legend-row">

            <span class="legend-dot legend-confirmee"></span>

            <span>Confirmées</span>

            <strong>${stats.confirmees}</strong>

          </div>

          <div class="dashboard-legend-row">

            <span class="legend-dot legend-terminee"></span>

            <span>Terminées</span>

            <strong>${stats.terminees}</strong>

          </div>

          <div class="dashboard-legend-row">

            <span class="legend-dot legend-attente"></span>

            <span>En attente</span>

            <strong>${stats.enAttente}</strong>

          </div>

          <div class="dashboard-legend-row">

            <span class="legend-dot legend-refusee"></span>

            <span>Refusées</span>

            <strong>${stats.refusees}</strong>

          </div>

        </div>

      </div>

      <a class="dashboard-link"
         href="${ctx}/admin/reservations">

        Toutes les réservations

        <i class="fa-solid fa-arrow-right"></i>

      </a>

    </section>

    <!-- Suivi opérationnel -->

    <section class="espace-card dashboard-panel">

      <div class="dashboard-panel-heading">

        <div>

          <h2>Suivi opérationnel</h2>

          <p>État de la modération</p>

        </div>

        <i class="fa-solid fa-list-check"></i>

      </div>

      <a class="dashboard-task"
         href="${ctx}/admin/litiges?statut=OUVERT">

                <span class="dashboard-task-icon task-danger">

                    <i class="fa-solid fa-scale-balanced"></i>

                </span>

        <div>

          <strong>Litiges ouverts</strong>

          <small>
            Problèmes à examiner
          </small>

        </div>

        <span class="dashboard-task-count">

          ${stats.nbLitigesOuverts}

        </span>

      </a>

      <a class="dashboard-task"
         href="${ctx}/admin/utilisateurs?statut=SUSPENDU">

                <span class="dashboard-task-icon task-warning">

                    <i class="fa-solid fa-user-lock"></i>

                </span>

        <div>

          <strong>Comptes suspendus</strong>

          <small>Utilisateurs bloqués</small>

        </div>

        <span class="dashboard-task-count">

          ${stats.nbComptesSuspendus}

        </span>

      </a>

      <a class="dashboard-task"
         href="${ctx}/admin/annonces?statut=INACTIVE">

                <span class="dashboard-task-icon">

                    <i class="fa-solid fa-box-archive"></i>

                </span>

        <div>

          <strong>Annonces inactives</strong>

          <small>Absentes du catalogue</small>

        </div>

        <span class="dashboard-task-count">

          ${stats.nbAnnonces - stats.nbAnnoncesActives}

        </span>

      </a>

      <a class="dashboard-task"
         href="${ctx}/admin/avis?statut=MASQUE">

                <span class="dashboard-task-icon">

                    <i class="fa-solid fa-eye-slash"></i>

                </span>

        <div>

          <strong>Avis masqués</strong>

          <small>Commentaires modérés</small>

        </div>

        <span class="dashboard-task-count">

          ${stats.nbAvisMasques}

        </span>

      </a>

    </section>

  </div>

  <!-- Dernières réservations -->

  <section class="espace-card dashboard-panel">

    <div class="dashboard-panel-heading">

      <div>

        <h2>Dernières réservations</h2>

        <p>Les cinq dernières locations enregistrées</p>

      </div>

      <a class="btn btn-outline"
         href="${ctx}/admin/reservations">

        Voir toutes

      </a>

    </div>

    <c:choose>

      <c:when test="${empty reservationsRecentes}">

        <div class="admin-empty">

          <i class="fa-solid fa-calendar-xmark"></i>

          <h3>Aucune réservation enregistrée</h3>

        </div>

      </c:when>

      <c:otherwise>

        <div class="admin-table-wrap">

          <table class="admin-table">

            <thead>

            <tr>

              <th>ID</th>
              <th>Matériel</th>
              <th>Locataire</th>
              <th>Date début</th>
              <th>Date fin</th>
              <th>Statut</th>

            </tr>

            </thead>

            <tbody>

            <c:forEach var="r"
                       items="${reservationsRecentes}">

              <tr>

                <td>#${r.id}</td>

                <td>

                  <strong>

                    <c:out value="${r.annonce.titre}"/>

                  </strong>

                </td>

                <td>

                  <c:out value="${r.locataire.nom}"/>

                </td>

                <td>

                  <c:out value="${r.dateDebut}"/>

                </td>

                <td>

                  <c:out value="${r.dateFin}"/>

                </td>

                <td>

                                    <span class="status status-${r.statut}">

                                        <c:choose>

                                          <c:when test="${r.statut eq 'EN_ATTENTE'}">
                                            En attente
                                          </c:when>

                                          <c:when test="${r.statut eq 'CONFIRMEE'}">
                                            Confirmée
                                          </c:when>

                                          <c:when test="${r.statut eq 'REFUSEE'}">
                                            Refusée
                                          </c:when>

                                          <c:otherwise>
                                            Terminée
                                          </c:otherwise>

                                        </c:choose>

                                    </span>

                </td>

              </tr>

            </c:forEach>

            </tbody>

          </table>

        </div>

      </c:otherwise>

    </c:choose>

  </section>

</main>

</body>
</html>