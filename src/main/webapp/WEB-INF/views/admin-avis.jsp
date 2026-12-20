<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Gestion des avis | RentIt</title>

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
      <h1>Gestion des avis</h1>
      <p>Consultez et modérez les avis des locataires.</p>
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
          class="admin-filter-form admin-filter-simple">

      <div class="admin-filter-field">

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

      </div>

      <button type="submit" class="btn btn-primary">
        <i class="fa-solid fa-filter"></i>
        Filtrer
      </button>

    </form>

    <span class="admin-result-count">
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

              <span class="admin-status ${a.visible ? 'admin-status-cloture' : 'admin-status-ouvert'}">

                  ${a.visible ? 'Visible' : 'Masqué'}

              </span>

            </div>

            <p class="muted">

              <i class="fa-regular fa-user"></i>

              Publié par

              <strong>
                <c:out value="${a.reservation.locataire.nom}"/>
              </strong>

            </p>

            <p class="muted">
              Réservation #${a.reservation.id}
            </p>

            <div class="admin-avis-stars"
                 aria-label="Note : ${a.note} sur 5">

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

              Date de publication :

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

              <input type="hidden"
                     name="action"
                     value="${a.visible ? 'masquer' : 'publier'}">

              <button type="submit"
                      class="btn ${a.visible ? 'btn-danger' : 'btn-primary'}">

                <i class="fa-solid ${a.visible ? 'fa-eye-slash' : 'fa-eye'}"></i>

                  ${a.visible ? "Masquer l'avis" : "Republier l'avis"}

              </button>

            </form>

          </article>

        </c:forEach>

      </div>

    </c:otherwise>

  </c:choose>

</main>

</body>
</html>