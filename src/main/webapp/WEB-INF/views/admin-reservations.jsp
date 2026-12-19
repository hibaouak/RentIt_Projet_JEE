<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="fr">

<head>

  <meta charset="UTF-8">

  <meta name="viewport"
        content="width=device-width, initial-scale=1.0">

  <title>Gestion des réservations | RentIt</title>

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

<main class="container page-espace">

  <a class="back-link" href="${ctx}/admin">
    ← Retour au tableau de bord
  </a>

  <div class="admin-welcome">

    <div>

      <h1>Gestion des réservations</h1>

      <p>Supervisez toutes les locations de RentIt.</p>

    </div>

    <i class="fa-solid fa-calendar-check"></i>

  </div>

  <div class="admin-filter-bar">

    <form method="get"
          action="${ctx}/admin/reservations"
          class="admin-filter-form">

      <input type="text"
             name="motCle"
             placeholder="Produit, utilisateur ou ID..."
             value="<c:out value='${motCle}'/>">

      <select name="statut">

        <option value="TOUS"
        ${statut eq 'TOUS' ? 'selected' : ''}>
          Toutes les réservations
        </option>

        <option value="EN_ATTENTE"
        ${statut eq 'EN_ATTENTE' ? 'selected' : ''}>
          En attente
        </option>

        <option value="CONFIRMEE"
        ${statut eq 'CONFIRMEE' ? 'selected' : ''}>
          Confirmées
        </option>

        <option value="REFUSEE"
        ${statut eq 'REFUSEE' ? 'selected' : ''}>
          Refusées
        </option>

        <option value="TERMINEE"
        ${statut eq 'TERMINEE' ? 'selected' : ''}>
          Terminées
        </option>

      </select>

      <button class="btn btn-primary"
              type="submit">

        Rechercher

      </button>

    </form>

    <span class="muted">
            ${fn:length(reservations)} réservation(s)
        </span>

  </div>

  <section class="espace-card">

    <c:choose>

      <c:when test="${empty reservations}">

        <div class="admin-empty">

          <i class="fa-solid fa-calendar-xmark"></i>

          <h2>Aucune réservation trouvée</h2>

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
              <th>Propriétaire</th>
              <th>Date début</th>
              <th>Date fin</th>
              <th>Durée</th>
              <th>Statut</th>
            </tr>

            </thead>

            <tbody>

            <c:forEach var="r" items="${reservations}">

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
                  <c:out value="${r.annonce.proprietaire.nom}"/>
                </td>

                <td>
                  <c:out value="${r.dateDebut}"/>
                </td>

                <td>
                  <c:out value="${r.dateFin}"/>
                </td>

                <td>
                    ${r.nombreJours} jour(s)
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