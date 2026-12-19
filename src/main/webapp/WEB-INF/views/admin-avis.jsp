<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="fr">

<head>

  <meta charset="UTF-8">

  <meta name="viewport"
        content="width=device-width, initial-scale=1.0">

  <title>Gestion des avis | RentIt</title>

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

      <h1>Gestion des avis</h1>

      <p>
        Consultez et modérez les avis publiés
        par les locataires.
      </p>

    </div>

    <i class="fa-solid fa-star"></i>

  </div>

  <c:if test="${param.success eq '1'}">

    <div class="alert-success">

      La visibilité de l'avis a été modifiée avec succès.

    </div>

  </c:if>

  <div class="admin-filter-bar">

    <form action="${ctx}/admin/avis"
          method="get"
          class="admin-filter-form">

      <label for="statut">Visibilité</label>

      <select name="statut" id="statut">

        <option value="TOUS"
        ${statut eq 'TOUS' ? 'selected' : ''}>
          Tous les avis
        </option>

        <option value="VISIBLE"
        ${statut eq 'VISIBLE' ? 'selected' : ''}>
          Avis visibles
        </option>

        <option value="MASQUE"
        ${statut eq 'MASQUE' ? 'selected' : ''}>
          Avis masqués
        </option>

      </select>

      <button class="btn btn-primary"
              type="submit">

        Filtrer

      </button>

    </form>

    <span class="muted">
            ${fn:length(avis)} avis
        </span>

  </div>

  <c:choose>

    <c:when test="${empty avis}">

      <div class="espace-card admin-empty">

        <i class="fa-regular fa-star"></i>

        <h2>Aucun avis trouvé</h2>

      </div>

    </c:when>

    <c:otherwise>

      <div class="admin-avis-grid">

        <c:forEach var="a" items="${avis}">

          <article class="espace-card admin-avis-card">

            <div class="card-heading">

              <div>

                                <span class="muted">
                                    Avis #${a.id}
                                </span>

                <h2>

                  <c:out value="${a.reservation.annonce.titre}"/>

                </h2>

              </div>

              <c:choose>

                <c:when test="${a.visible}">

                                    <span class="admin-status admin-status-cloture">

                                        Visible

                                    </span>

                </c:when>

                <c:otherwise>

                                    <span class="admin-status admin-status-ouvert">

                                        Masqué

                                    </span>

                </c:otherwise>

              </c:choose>

            </div>

            <p class="muted">

              Publié par

              <strong>

                <c:out value="${a.reservation.locataire.nom}"/>

              </strong>

            </p>

            <p class="muted">

              Réservation #${a.reservation.id}

            </p>

            <div class="admin-avis-stars">

              <c:forEach begin="1" end="5" var="i">

                <c:choose>

                  <c:when test="${i le a.note}">

                    <i class="fa-solid fa-star"></i>

                  </c:when>

                  <c:otherwise>

                    <i class="fa-regular fa-star"></i>

                  </c:otherwise>

                </c:choose>

              </c:forEach>

              <strong>${a.note}/5</strong>

            </div>

            <div class="admin-litige-description">

              <p>

                <c:out value="${a.commentaire}"/>

              </p>

            </div>

            <p class="muted">

              Date :

              <c:out value="${a.datePublication}"/>

            </p>

            <form method="post"
                  action="${ctx}/admin/avis"
                  onsubmit="return confirm('Confirmer cette modification de visibilité ?');">

              <input type="hidden"
                     name="avisId"
                     value="${a.id}">

              <input type="hidden"
                     name="csrfAdminAvis"
                     value="<c:out value='${sessionScope.csrfAdminAvis}'/>">

              <c:choose>

                <c:when test="${a.visible}">

                  <input type="hidden"
                         name="action"
                         value="masquer">

                  <button type="submit"
                          class="btn btn-danger">

                    <i class="fa-solid fa-eye-slash"></i>

                    Masquer l'avis

                  </button>

                </c:when>

                <c:otherwise>

                  <input type="hidden"
                         name="action"
                         value="publier">

                  <button type="submit"
                          class="btn btn-primary">

                    <i class="fa-solid fa-eye"></i>

                    Republier l'avis

                  </button>

                </c:otherwise>

              </c:choose>

            </form>

          </article>

        </c:forEach>

      </div>

    </c:otherwise>

  </c:choose>

</main>

</body>
</html>