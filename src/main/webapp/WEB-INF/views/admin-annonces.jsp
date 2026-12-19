<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="fr">

<head>

  <meta charset="UTF-8">
  <meta name="viewport"
        content="width=device-width, initial-scale=1.0">

  <title>Gestion des annonces | RentIt</title>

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

<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<main class="container page-espace">

  <a class="back-link" href="${ctx}/admin">
    ← Retour au tableau de bord
  </a>

  <div class="admin-welcome">

    <div>

      <h1>Gestion des annonces</h1>

      <p>Supervisez le matériel publié sur RentIt.</p>

    </div>

    <i class="fa-solid fa-box-open"></i>

  </div>

  <c:if test="${param.success eq '1'}">

    <div class="alert-success">
      L'état de l'annonce a été modifié avec succès.
    </div>

  </c:if>

  <div class="admin-filter-bar">

    <form action="${ctx}/admin/annonces"
          method="get"
          class="admin-filter-form">

      <input type="text"
             name="motCle"
             placeholder="Produit ou propriétaire..."
             value="<c:out value='${motCle}'/>">

      <select name="statut">

        <option value="TOUS"
        ${statut eq 'TOUS' ? 'selected' : ''}>
          Toutes les annonces
        </option>

        <option value="ACTIVE"
        ${statut eq 'ACTIVE' ? 'selected' : ''}>
          Actives
        </option>

        <option value="INACTIVE"
        ${statut eq 'INACTIVE' ? 'selected' : ''}>
          Inactives
        </option>

      </select>

      <button type="submit"
              class="btn btn-primary">

        Rechercher

      </button>

    </form>

    <span class="muted">
            ${fn:length(annonces)} annonce(s)
        </span>

  </div>

  <section class="espace-card">

    <c:choose>

      <c:when test="${empty annonces}">

        <div class="admin-empty">

          <i class="fa-solid fa-box-open"></i>

          <h2>Aucune annonce trouvée</h2>

        </div>

      </c:when>

      <c:otherwise>

        <div class="admin-table-wrap">

          <table class="admin-table">

            <thead>

            <tr>

              <th>Photo</th>
              <th>Matériel</th>
              <th>Propriétaire</th>
              <th>Prix / jour</th>
              <th>État</th>
              <th>Action</th>

            </tr>

            </thead>

            <tbody>

            <c:forEach var="a" items="${annonces}">

              <tr>

                <td>

                  <c:choose>

                    <c:when test="${not empty a.image}">

                      <c:choose>

                        <c:when test="${a.image.matches('[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}[.]png')}">

                          <c:url var="imageUrl"
                                 value="/photos/${a.image}"/>

                        </c:when>

                        <c:otherwise>

                          <c:url var="imageUrl"
                                 value="/assets/images/${a.image}"/>

                        </c:otherwise>

                      </c:choose>

                      <img class="admin-product-image"
                           src="<c:out value='${imageUrl}'/>"
                           alt="<c:out value='${a.titre}'/>">

                    </c:when>

                    <c:otherwise>

                      <i class="fa-solid fa-box"></i>

                    </c:otherwise>

                  </c:choose>

                </td>

                <td>

                  <strong>
                    <c:out value="${a.titre}"/>
                  </strong>

                  <p class="muted">
                    Annonce #${a.id}
                  </p>

                </td>

                <td>

                  <c:out value="${a.proprietaire.nom}"/>

                </td>

                <td>

                  <fmt:formatNumber
                          value="${a.prixParJour}"
                          minFractionDigits="2"
                          maxFractionDigits="2"/> DH

                </td>

                <td>

                  <c:choose>

                    <c:when test="${a.active}">

                                            <span class="admin-status admin-status-cloture">
                                                Active
                                            </span>

                    </c:when>

                    <c:otherwise>

                                            <span class="admin-status admin-status-ouvert">
                                                Inactive
                                            </span>

                    </c:otherwise>

                  </c:choose>

                </td>

                <td>

                  <form method="post"
                        action="${ctx}/admin/annonces"
                        onsubmit="return confirm('Confirmer la modification de cette annonce ?');">

                    <input type="hidden"
                           name="annonceId"
                           value="${a.id}">

                    <input type="hidden"
                           name="csrfAdminAnnonce"
                           value="<c:out value='${sessionScope.csrfAdminAnnonce}'/>">

                    <c:choose>

                      <c:when test="${a.active}">

                        <input type="hidden"
                               name="action"
                               value="desactiver">

                        <button class="btn btn-danger"
                                type="submit">

                          Désactiver

                        </button>

                      </c:when>

                      <c:otherwise>

                        <input type="hidden"
                               name="action"
                               value="reactiver">

                        <button class="btn btn-primary"
                                type="submit">

                          Réactiver

                        </button>

                      </c:otherwise>

                    </c:choose>

                  </form>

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